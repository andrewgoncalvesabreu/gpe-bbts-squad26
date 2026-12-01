export interface DashboardIndicador {
  id: string
  nome: string
  unidade: string
  valorAtual: number | null
  valorMeta: number | null
  percentualAtingimento: number | null
}

export interface DashboardResumo {
  quantidadeParcerias: number
  parceriasPorStatus: Record<string, number>
  totalInvestido: number
  beneficiosEsperados: string[]
  indicadores: DashboardIndicador[]
}

export interface DashboardFiltros {
  parceiroId?: string
  inicio?: string
  fim?: string
  areaDemandante?: string
}
