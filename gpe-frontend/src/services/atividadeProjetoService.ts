import { api } from './api'
import type { AtividadeProjeto, AtividadeProjetoPayload } from '../types/monitoramento'

export const atividadeProjetoService = {
  listar: (projetoId: string) =>
    api.get<AtividadeProjeto[]>(`/projetos/${projetoId}/atividades`).then(({ data }) => data),
  criar: (projetoId: string, payload: AtividadeProjetoPayload) =>
    api.post<AtividadeProjeto>(`/projetos/${projetoId}/atividades`, payload).then(({ data }) => data),
  atualizar: (projetoId: string, id: string, payload: AtividadeProjetoPayload) =>
    api.put<AtividadeProjeto>(`/projetos/${projetoId}/atividades/${id}`, payload).then(({ data }) => data),
  excluir: (projetoId: string, id: string) =>
    api.delete<void>(`/projetos/${projetoId}/atividades/${id}`).then(() => undefined),
}
