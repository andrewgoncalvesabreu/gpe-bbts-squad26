import { api } from './api'
import type { EvidenciaEntrega } from '../types/monitoramento'

export const evidenciaEntregaService = {
  listar: (entregaId: string) =>
    api.get<EvidenciaEntrega[]>(`/entregas/${entregaId}/evidencias`).then(({ data }) => data),
  enviar: (entregaId: string, arquivo: File) => {
    const formData = new FormData()
    formData.append('arquivo', arquivo)
    return api.post<EvidenciaEntrega>(`/entregas/${entregaId}/evidencias`, formData).then(({ data }) => data)
  },
  baixar: (id: string) =>
    api.get<Blob>(`/evidencias/${id}/download`, { responseType: 'blob' }).then(({ data }) => data),
  excluir: (id: string) => api.delete<void>(`/evidencias/${id}`).then(() => undefined),
}
