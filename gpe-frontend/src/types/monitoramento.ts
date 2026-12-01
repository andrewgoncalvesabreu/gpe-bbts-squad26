export interface AtividadeProjeto {
  id: string
  projetoId: string
  titulo: string
  descricao: string
  responsavel: string | null
  dataInicio: string
  dataFim: string | null
  status: string
  dataCriacao: string
}

export interface AtividadeProjetoPayload {
  titulo: string
  descricao: string
  responsavel?: string
  dataInicio: string
  dataFim?: string
  status: string
}

export interface EvidenciaEntrega {
  id: string
  entregaId: string
  nomeOriginal: string
  tipoConteudo: string
  tamanhoBytes: number
  dataCriacao: string
}

export interface Indicador {
  id: string
  parceriaId: string | null
  projetoId: string | null
  nome: string
  descricao: string | null
  unidade: string
  operacaoApuracao: 'SOMA' | 'MEDIA' | 'CONTAGEM'
  valorApurado: number | null
  dataCriacao: string
}

export interface IndicadorPayload {
  parceriaId?: string
  projetoId?: string
  nome: string
  descricao?: string
  unidade: string
  operacaoApuracao: 'SOMA' | 'MEDIA' | 'CONTAGEM'
}

export interface MedicaoIndicador {
  id: string
  indicadorId: string
  valor: number
  dataMedicao: string
  observacao: string | null
}

export interface MedicaoIndicadorPayload {
  valor: number
  dataMedicao: string
  observacao?: string
}

export interface MetaIndicador {
  id: string
  indicadorId: string
  nome: string
  valorAlvo: number
  dataInicio: string
  dataFim: string
}

export interface MetaIndicadorPayload {
  nome: string
  valorAlvo: number
  dataInicio: string
  dataFim: string
}
