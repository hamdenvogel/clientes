import { AfterViewInit, Component } from '@angular/core';
import { Observable } from 'rxjs';
import { LoadingService } from './loading.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements AfterViewInit {
  title = 'Clientes Mais+';
  loading$: Observable<boolean>;

  constructor(private loadingService: LoadingService) {
    this.loading$ = this.loadingService.loading$;
  }

  ngAfterViewInit(): void {
    this.dismissBootSplash();
  }

  private dismissBootSplash(): void {
    const splash = document.getElementById('app-boot-splash');
    if (!splash || splash.classList.contains('is-done')) {
      return;
    }
    splash.classList.add('is-done');
    splash.setAttribute('aria-busy', 'false');
    window.setTimeout(() => {
      if (splash.parentNode) {
        splash.parentNode.removeChild(splash);
      }
    }, 380);
  }
}
