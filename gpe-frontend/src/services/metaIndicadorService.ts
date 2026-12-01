import { api } from './api'
import type { MetaIndicador, MetaIndicadorPayload } from '../types/monitoramento'

export const metaIndicadorService = {
  listar: (indicadorId: string) =>
    api.get<MetaIndicador[]>(`/indicadores/${indicadorId}/metas`).then(({ data }) => data),
  criar: (indicadorId: string, payload: MetaIndicadorPayload) =>
    api.post<MetaIndicador>(`/indicadores/${indicadorId}/metas`, payload).then(({ data }) => data),
  atualizar: (indicadorId: string, id: string, payload: MetaIndicadorPayload) =>
    api.put<MetaIndicador>(`/indicadores/${indicadorId}/metas/${id}`, payload).then(({ data }) => data),
  excluir: (indicadorId: string, id: string) =>
    api.delete<void>(`/indicadores/${indicadorId}/metas/${id}`).then(() => undefined),
}
