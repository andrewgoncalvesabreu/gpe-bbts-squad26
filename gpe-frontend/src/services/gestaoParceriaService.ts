import { api } from './api'
import type {
  AcaoMitigacao,
  AcaoMitigacaoPayload,
  LancamentoFinanceiro,
  LancamentoFinanceiroPayload,
  OrcamentoParceria,
  PrestacaoContas,
  RiscoParceria,
  RiscoParceriaPayload,
} from '../types/gestaoParceria'

const base = (parceriaId: string) => `/parcerias/${parceriaId}`

export const gestaoParceriaService = {
  listarRiscos: (parceriaId: string) =>
    api.get<RiscoParceria[]>(`${base(parceriaId)}/riscos`).then((response) => response.data),
  criarRisco: (parceriaId: string, payload: RiscoParceriaPayload) =>
    api.post<RiscoParceria>(`${base(parceriaId)}/riscos`, payload).then((response) => response.data),
  atualizarRisco: (parceriaId: string, riscoId: string, payload: RiscoParceriaPayload) =>
    api.put<RiscoParceria>(`${base(parceriaId)}/riscos/${riscoId}`, payload).then((response) => response.data),
  excluirRisco: (parceriaId: string, riscoId: string) =>
    api.delete<void>(`${base(parceriaId)}/riscos/${riscoId}`).then(() => undefined),
  criarAcao: (parceriaId: string, riscoId: string, payload: AcaoMitigacaoPayload) =>
    api.post<AcaoMitigacao>(`${base(parceriaId)}/riscos/${riscoId}/acoes`, payload).then((response) => response.data),
  atualizarAcao: (parceriaId: string, riscoId: string, acaoId: string, payload: AcaoMitigacaoPayload) =>
    api.put<AcaoMitigacao>(`${base(parceriaId)}/riscos/${riscoId}/acoes/${acaoId}`, payload)
      .then((response) => response.data),
  excluirAcao: (parceriaId: string, riscoId: string, acaoId: string) =>
    api.delete<void>(`${base(parceriaId)}/riscos/${riscoId}/acoes/${acaoId}`).then(() => undefined),
  listarLancamentos: (parceriaId: string) =>
    api.get<LancamentoFinanceiro[]>(`${base(parceriaId)}/lancamentos`).then((response) => response.data),
  criarLancamento: (parceriaId: string, payload: LancamentoFinanceiroPayload) =>
    api.post<LancamentoFinanceiro>(`${base(parceriaId)}/lancamentos`, payload).then((response) => response.data),
  atualizarLancamento: (parceriaId: string, lancamentoId: string, payload: LancamentoFinanceiroPayload) =>
    api.put<LancamentoFinanceiro>(`${base(parceriaId)}/lancamentos/${lancamentoId}`, payload)
      .then((response) => response.data),
  excluirLancamento: (parceriaId: string, lancamentoId: string) =>
    api.delete<void>(`${base(parceriaId)}/lancamentos/${lancamentoId}`).then(() => undefined),
  obterOrcamento: (parceriaId: string) =>
    api.get<OrcamentoParceria>(`${base(parceriaId)}/orcamento`).then((response) => response.data),
  salvarOrcamento: (parceriaId: string, valorOrcado: number) =>
    api.put<OrcamentoParceria>(`${base(parceriaId)}/orcamento`, { valorOrcado }).then((response) => response.data),
  obterPrestacaoContas: (parceriaId: string) =>
    api.get<PrestacaoContas>(`${base(parceriaId)}/prestacao-contas`).then((response) => response.data),
}
