import {
  AfterViewInit,
  Component,
  ElementRef,
  HostListener,
  Input,
  OnChanges,
  OnDestroy,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import * as L from 'leaflet';
import { Entrega } from 'src/app/entrega/entrega';

@Component({
  selector: 'app-entrega-mapa',
  templateUrl: './entrega-mapa.component.html',
  styleUrls: ['./entrega-mapa.component.css']
})
export class EntregaMapaComponent implements AfterViewInit, OnChanges, OnDestroy {

  @Input() entrega: Entrega;
  @Input() motoLat: number = null;
  @Input() motoLng: number = null;

  @ViewChild('mapHost', { static: false }) mapHost: ElementRef<HTMLDivElement>;

  maximizado = false;
  private map: L.Map = null;
  private routeLine: L.Polyline = null;
  private lojaMarker: L.Marker = null;
  private destMarker: L.Marker = null;
  private motoMarker: L.Marker = null;
  private tileLayer: L.TileLayer = null;
  private viewReady = false;
  private resizeObserver: any = null;
  /** Depois que o usuário dá zoom/pan, não forçar fitBounds. */
  usuarioControlaZoom = false;
  private ultimaEntregaId: number = null;

  ngAfterViewInit(): void {
    this.viewReady = true;
    this.ensureMap(true);
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!this.viewReady) {
      return;
    }
    const entregaMudou = !!(changes['entrega']
      && this.entrega?.id != null
      && +this.entrega.id !== +this.ultimaEntregaId);
    if (entregaMudou) {
      this.usuarioControlaZoom = false;
      this.ensureMap(true);
      return;
    }
    if (changes['entrega'] || changes['motoLat'] || changes['motoLng']) {
      this.ensureMap(false);
      this.syncLayers(false);
    }
  }

  ngOnDestroy(): void {
    this.teardownMap();
    if (this.resizeObserver) {
      this.resizeObserver.disconnect();
      this.resizeObserver = null;
    }
  }

  get temCoordenadas(): boolean {
    return this.entrega != null
      && this.entrega.lojaLat != null
      && this.entrega.lojaLng != null
      && this.entrega.destinoLat != null
      && this.entrega.destinoLng != null;
  }

  maximizar(): void {
    this.maximizado = true;
    setTimeout(() => {
      if (this.map) {
        this.map.invalidateSize();
        if (!this.usuarioControlaZoom) {
          this.fitBounds(true);
        }
      }
    }, 80);
  }

  fecharMaximizado(): void {
    this.maximizado = false;
    setTimeout(() => {
      if (this.map) {
        this.map.invalidateSize();
        if (!this.usuarioControlaZoom) {
          this.fitBounds(false);
        }
      }
    }, 80);
  }

  recentrar(): void {
    this.usuarioControlaZoom = false;
    this.fitBounds(this.maximizado);
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.maximizado) {
      this.fecharMaximizado();
    }
  }

  private ensureMap(refit: boolean): void {
    if (!this.temCoordenadas || !this.mapHost?.nativeElement) {
      return;
    }
    const criando = !this.map;
    if (criando) {
      this.map = L.map(this.mapHost.nativeElement, {
        zoomControl: true,
        attributionControl: true,
        scrollWheelZoom: true
      });
      this.tileLayer = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
      }).addTo(this.map);

      this.map.on('zoomstart dragstart', () => {
        this.usuarioControlaZoom = true;
      });

      if (typeof (window as any).ResizeObserver !== 'undefined') {
        this.resizeObserver = new (window as any).ResizeObserver(() => {
          if (this.map) {
            this.map.invalidateSize({ animate: false });
          }
        });
        this.resizeObserver.observe(this.mapHost.nativeElement);
      }
    }

    if (this.entrega?.id != null) {
      this.ultimaEntregaId = +this.entrega.id;
    }

    this.syncLayers(criando || (refit && !this.usuarioControlaZoom));

    if (criando || (refit && !this.usuarioControlaZoom)) {
      setTimeout(() => {
        if (this.map) {
          this.map.invalidateSize();
          if (!this.usuarioControlaZoom) {
            this.fitBounds(this.maximizado);
          }
        }
      }, 50);
    }
  }

  private syncLayers(refit: boolean): void {
    if (!this.map || !this.temCoordenadas) {
      return;
    }
    const loja: L.LatLngExpression = [Number(this.entrega.lojaLat), Number(this.entrega.lojaLng)];
    const dest: L.LatLngExpression = [Number(this.entrega.destinoLat), Number(this.entrega.destinoLng)];
    const moto = this.motoLatLng();

    if (!this.routeLine) {
      this.routeLine = L.polyline([loja, dest], {
        color: '#ea580c',
        weight: 4,
        opacity: 0.85,
        dashArray: '8 6'
      }).addTo(this.map);
    } else {
      this.routeLine.setLatLngs([loja, dest]);
    }

    if (!this.lojaMarker) {
      this.lojaMarker = L.marker(loja, {
        icon: this.pinIcon('loja', 'fa-store', this.entrega.lojaNome || 'Loja'),
        title: this.entrega.lojaNome || 'Loja',
        zIndexOffset: 200
      }).addTo(this.map);
    } else {
      this.lojaMarker.setLatLng(loja);
    }

    if (!this.destMarker) {
      this.destMarker = L.marker(dest, {
        icon: this.pinIcon('casa', 'fa-home', 'Cliente'),
        title: 'Cliente',
        zIndexOffset: 200
      }).addTo(this.map);
    } else {
      this.destMarker.setLatLng(dest);
    }

    if (!this.motoMarker) {
      this.motoMarker = L.marker(moto, {
        icon: this.pinIcon('moto', 'fa-motorcycle', 'Parceiro'),
        title: this.entrega.parceiroNome || 'Parceiro',
        zIndexOffset: 400
      }).addTo(this.map);
    } else {
      this.motoMarker.setLatLng(moto);
    }

    if (refit) {
      this.fitBounds(this.maximizado);
    } else if (!this.usuarioControlaZoom && !this.map.getBounds().pad(-0.15).contains(moto)) {
      this.map.panTo(moto, { animate: true });
    }
  }

  private fitBounds(loose: boolean): void {
    if (!this.map || !this.temCoordenadas) {
      return;
    }
    const loja: L.LatLngExpression = [Number(this.entrega.lojaLat), Number(this.entrega.lojaLng)];
    const dest: L.LatLngExpression = [Number(this.entrega.destinoLat), Number(this.entrega.destinoLng)];
    const moto = this.motoLatLng();
    const bounds = L.latLngBounds([loja, dest, moto]);
    this.map.fitBounds(bounds.pad(loose ? 0.15 : 0.25), {
      animate: true,
      maxZoom: loose ? 17 : 15
    });
  }

  private motoLatLng(): L.LatLngExpression {
    const lat = this.motoLat != null ? Number(this.motoLat)
      : (this.entrega.atualLat != null ? Number(this.entrega.atualLat) : Number(this.entrega.lojaLat));
    const lng = this.motoLng != null ? Number(this.motoLng)
      : (this.entrega.atualLng != null ? Number(this.entrega.atualLng) : Number(this.entrega.lojaLng));
    return [lat, lng];
  }

  private pinIcon(kind: 'loja' | 'casa' | 'moto', fa: string, label: string): L.DivIcon {
    return L.divIcon({
      className: `enc-leaflet-pin enc-leaflet-pin--${kind}`,
      html: `<span class="enc-leaflet-pin__dot"><i class="fas ${fa}"></i></span>`
        + `<span class="enc-leaflet-pin__label">${label}</span>`,
      iconSize: [36, 42],
      iconAnchor: [18, 36]
    });
  }

  private teardownMap(): void {
    if (this.map) {
      this.map.off('zoomstart dragstart');
      this.map.remove();
      this.map = null;
    }
    this.routeLine = null;
    this.lojaMarker = null;
    this.destMarker = null;
    this.motoMarker = null;
    this.tileLayer = null;
    this.usuarioControlaZoom = false;
    this.ultimaEntregaId = null;
  }
}
