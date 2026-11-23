import { Component, OnInit } from '@angular/core';
import { ChartDataSets, ChartOptions, ChartType } from 'chart.js';
import { Color, Label, SingleDataSet } from 'ng2-charts';
import { GraficoService } from '../grafico.service';
import { GraficoStatusPacotePercentual } from '../graficoStatusPacotePercentual';
import { ValorPercentual } from '../valorPercentual';
import { ProdutoService } from '../produto.service';
import { Produto } from '../produto/produto';

@Component({
  selector: 'app-graficos',
  templateUrl: './graficos.component.html',
  styleUrls: ['./graficos.component.css']
})
export class GraficosComponent implements OnInit {
  valorPercentual: ValorPercentual[];
  graficoStatusPacotePercentual: GraficoStatusPacotePercentual;
  produtosPorCategoria: { categoria: string; quantidade: number }[] = [];

  barChartLabels: Label[];
  barChartData: ChartDataSets[] = [];
  barChartOptions: ChartOptions = {
    responsive: true
  };
  barChartPlugins = [];
  barChartLegend = true;
  barChartType: ChartType = 'bar';

  lineChartLabels: Label[];
  lineChartData: ChartDataSets[] = [];
  lineChartOptions: ChartOptions = {
    responsive: true
  };
  lineChartColors: Color[] = [
    { // dark grey
      backgroundColor: 'rgba(77,83,96,0.2)',
      borderColor: 'rgba(77,83,96,1)',
    },
    { // red
      backgroundColor: 'rgba(255,0,0,0.3)',
      borderColor: 'red',
    }
  ];
  lineChartLegend = true;
  lineChartType: ChartType = 'line';
  lineChartPlugins = [];

  pieChartOptions: ChartOptions = {
    responsive: true,
  };
  pieChartLabels: Label[];
  pieChartData: SingleDataSet = [];
  pieChartType: ChartType = 'pie';
  pieChartLegend = true;
  pieChartPlugins = [];
  pieChartColors: Array<any> = [{
    backgroundColor: ['#fc5858', '#19d863', '#fdf57d'],
    borderColor: ['rgba(252, 235, 89, 0.2)', 'rgba(77, 152, 202, 0.2)', 'rgba(241, 107, 119, 0.2)']
  }];

  doughnutChartOptions: ChartOptions = {
    responsive: true,
    legend: { position: 'right' }
  };
  doughnutChartLabels: Label[] = [];
  doughnutChartData: SingleDataSet = [];
  doughnutChartType: ChartType = 'doughnut';
  doughnutChartLegend = true;
  doughnutChartPlugins = [];
  doughnutChartColors: Array<any> = [{
    backgroundColor: [
      '#1D4ED8', '#0EA5E9', '#22D3EE', '#F59E0B', '#EF4444',
      '#10B981', '#8B5CF6', '#EC4899', '#64748B', '#14B8A6'
    ]
  }];

  constructor(
    private graficoService: GraficoService,
    private produtoService: ProdutoService
  ) {
    this.graficoStatusPacotePercentual = new GraficoStatusPacotePercentual();
  }

  ngOnInit(): void {
    this.graficoService
      .statusAtendimentoPorPeriodo()
      .subscribe(resposta => {
        this.lineChartLabels = resposta.mes_ano;
        this.lineChartData = [
          { data: resposta.em_atendimento, label: 'Em Atendimento' },
          { data: resposta.finalizado, label: 'Finalizado' },
          { data: resposta.cancelado, label: 'Cancelado' }
        ];
      });

    this.graficoService
      .statusAtendimentoSomatorio()
      .subscribe(resposta => {
        this.pieChartLabels = resposta.status_atendimento;
        this.pieChartData = resposta.quantidade;
      });

    this.graficoService
      .statusPacotePercentual()
      .subscribe(resposta => {
        this.graficoStatusPacotePercentual = resposta;
        this.valorPercentual = [
          { PERCENTUAL: resposta.a_percentual, STATUS: 'Aguardando Atendimento', corSelecionada: '#ED7D31' },
          { PERCENTUAL: resposta.i_percentual, STATUS: 'Iniciado', corSelecionada: '#EED60E' },
          { PERCENTUAL: resposta.e_percentual, STATUS: 'Em Atendimento', corSelecionada: '#0EEEEB' },
          { PERCENTUAL: resposta.c_percentual, STATUS: 'Cancelado', corSelecionada: '#EB77A3' },
          { PERCENTUAL: resposta.f_percentual, STATUS: 'Finalizado', corSelecionada: '#555555' }
        ];
      });

    this.graficoService
      .tipoServicoPorPeriodo()
      .subscribe(resposta => {
        this.barChartLabels = resposta.mes_ano;
        this.barChartData = [
          { data: resposta.unitario, label: 'Unitário' },
          { data: resposta.pacote, label: 'Pacote' }
        ];
      });

    this.carregarProdutosPorCategoria();
  }

  private carregarProdutosPorCategoria(): void {
    this.produtoService.obterTodos().subscribe({
      next: (produtos: Produto[]) => {
        const mapa = new Map<string, number>();
        (produtos || []).forEach(p => {
          const cat = (p.categoria || 'Sem categoria').trim() || 'Sem categoria';
          mapa.set(cat, (mapa.get(cat) || 0) + 1);
        });
        this.produtosPorCategoria = Array.from(mapa.entries())
          .map(([categoria, quantidade]) => ({ categoria, quantidade }))
          .sort((a, b) => b.quantidade - a.quantidade);
        this.doughnutChartLabels = this.produtosPorCategoria.map(i => i.categoria);
        this.doughnutChartData = this.produtosPorCategoria.map(i => i.quantidade);
      },
      error: () => {
        this.produtosPorCategoria = [];
        this.doughnutChartLabels = [];
        this.doughnutChartData = [];
      }
    });
  }
}
