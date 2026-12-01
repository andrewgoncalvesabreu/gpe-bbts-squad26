import { api } from './api'
import type {
  Comite,
  ComiteParceria,
  ComiteParticipante,
  ComiteParticipantePayload,
  ComitePayload,
  ComitePendencia,
  ComitePendenciaPayload,
  ComiteReuniao,
  ComiteReuniaoPayload,
  StatusPendencia,
} from '../types/comite'

export const comiteService = {
  listarParcerias: () => api.get<ComiteParceria[]>('/parcerias').then((response) => response.data),
  listar: (parceriaId?: string) =>
    api.get<Comite[]>('/comites', { params: parceriaId ? { parceriaId } : undefined })
      .then((response) => response.data),
  criar: (payload: ComitePayload) => api.post<Comite>('/comites', payload).then((response) => response.data),
  atualizar: (id: string, payload: ComitePayload) =>
    api.put<Comite>(`/comites/${id}`, payload).then((response) => response.data),
  excluir: (id: string) => api.delete<void>(`/comites/${id}`).then(() => undefined),

  listarParticipantes: (comiteId: string) =>
    api.get<ComiteParticipante[]>(`/comites/${comiteId}/participantes`).then((response) => response.data),
  criarParticipante: (comiteId: string, payload: ComiteParticipantePayload) =>
    api.post<ComiteParticipante>(`/comites/${comiteId}/participantes`, payload).then((response) => response.data),
  atualizarParticipante: (comiteId: string, id: string, payload: ComiteParticipantePayload) =>
    api.put<ComiteParticipante>(`/comites/${comiteId}/participantes/${id}`, payload)
      .then((response) => response.data),
  excluirParticipante: (comiteId: string, id: string) =>
    api.delete<void>(`/comites/${comiteId}/participantes/${id}`).then(() => undefined),

  listarReunioes: (comiteId: string) =>
    api.get<ComiteReuniao[]>(`/comites/${comiteId}/reunioes`).then((response) => response.data),
  criarReuniao: (comiteId: string, payload: ComiteReuniaoPayload) =>
    api.post<ComiteReuniao>(`/comites/${comiteId}/reunioes`, payload).then((response) => response.data),
  atualizarReuniao: (comiteId: string, id: string, payload: ComiteReuniaoPayload) =>
    api.put<ComiteReuniao>(`/comites/${comiteId}/reunioes/${id}`, payload).then((response) => response.data),
  excluirReuniao: (comiteId: string, id: string) =>
    api.delete<void>(`/comites/${comiteId}/reunioes/${id}`).then(() => undefined),

  listarPendencias: (comiteId?: string) =>
    api.get<ComitePendencia[]>('/comites/pendencias', { params: comiteId ? { comiteId } : undefined })
      .then((response) => response.data),
  criarPendencia: (comiteId: string, reuniaoId: string, payload: ComitePendenciaPayload) =>
    api.post<ComitePendencia>(`/comites/${comiteId}/reunioes/${reuniaoId}/pendencias`, payload)
      .then((response) => response.data),
  atualizarPendencia: (id: string, payload: ComitePendenciaPayload) =>
    api.put<ComitePendencia>(`/comites/pendencias/${id}`, payload).then((response) => response.data),
  atualizarStatusPendencia: (id: string, status: StatusPendencia) =>
    api.patch<ComitePendencia>(`/comites/pendencias/${id}/status`, { status }).then((response) => response.data),
  excluirPendencia: (id: string) =>
    api.delete<void>(`/comites/pendencias/${id}`).then(() => undefined),
}
