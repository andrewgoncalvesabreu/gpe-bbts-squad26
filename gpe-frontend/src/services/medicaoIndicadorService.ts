import { api } from './api'
import type { MedicaoIndicador, MedicaoIndicadorPayload } from '../types/monitoramento'

export const medicaoIndicadorService = {
  listar: (indicadorId: string) =>
    api.get<MedicaoIndicador[]>(`/indicadores/${indicadorId}/medicoes`).then(({ data }) => data),
  criar: (indicadorId: string, payload: MedicaoIndicadorPayload) =>
    api.post<MedicaoIndicador>(`/indicadores/${indicadorId}/medicoes`, payload).then(({ data }) => data),
  atualizar: (indicadorId: string, id: string, payload: MedicaoIndicadorPayload) =>
    api.put<MedicaoIndicador>(`/indicadores/${indicadorId}/medicoes/${id}`, payload).then(({ data }) => data),
  excluir: (indicadorId: string, id: string) =>
    api.delete<void>(`/indicadores/${indicadorId}/medicoes/${id}`).then(() => undefined),
}
