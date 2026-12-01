import { api } from './api'
import type { Indicador, IndicadorPayload } from '../types/monitoramento'

export const indicadorService = {
  listar: (filters?: { parceriaId?: string; projetoId?: string }) =>
    api.get<Indicador[]>('/indicadores', { params: filters }).then(({ data }) => data),
  criar: (payload: IndicadorPayload) => api.post<Indicador>('/indicadores', payload).then(({ data }) => data),
  atualizar: (id: string, payload: IndicadorPayload) =>
    api.put<Indicador>(`/indicadores/${id}`, payload).then(({ data }) => data),
  excluir: (id: string) => api.delete<void>(`/indicadores/${id}`).then(() => undefined),
}
