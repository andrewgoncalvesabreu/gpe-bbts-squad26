import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import { useToast } from '../../components/common/toastContext'
import { gestaoParceriaService } from '../../services/gestaoParceriaService'
import { projetoService } from '../../services/projetoService'
import type { Parceria } from '../../types/projeto'
import type {
  AcaoMitigacao,
  AcaoMitigacaoPayload,
  LancamentoFinanceiro,
  LancamentoFinanceiroPayload,
  PrestacaoContas,
  RiscoParceria,
  RiscoParceriaPayload,
  StatusAcaoMitigacao,
  TipoLancamentoFinanceiro,
} from '../../types/gestaoParceria'
import { parseApiError } from '../../utils/apiError'

const moeda = (value: number) => new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value)
const criticidadeLabel: Record<RiscoParceria['criticidade'], string> = {
  BAIXA: 'Baixa',
  MODERADA: 'Moderada',
  ALTA: 'Alta',
  CRITICA: 'Crítica',
}
const statusAcoes: { label: string; value: StatusAcaoMitigacao }[] = [
  { label: 'Pendente', value: 'PENDENTE' },
  { label: 'Em andamento', value: 'EM_ANDAMENTO' },
  { label: 'Concluída', value: 'CONCLUIDA' },
  { label: 'Cancelada', value: 'CANCELADA' },
]
const tiposLancamento: { label: string; value: TipoLancamentoFinanceiro }[] = [
  { label: 'Receita', value: 'RECEITA' },
  { label: 'Despesa', value: 'DESPESA' },
]

export default function GestaoParceriasPage() {
  const toast = useToast()
  const [parcerias, setParcerias] = useState<Parceria[]>([])
  const [parceriaId, setParceriaId] = useState('')
  const [riscos, setRiscos] = useState<RiscoParceria[]>([])
  const [lancamentos, setLancamentos] = useState<LancamentoFinanceiro[]>([])
  const [prestacao, setPrestacao] = useState<PrestacaoContas | null>(null)
  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)

  const [riscoDialog, setRiscoDialog] = useState(false)
  const [riscoEditando, setRiscoEditando] = useState<RiscoParceria | null>(null)
  const [riscoDescricao, setRiscoDescricao] = useState('')
  const [riscoResponsavel, setRiscoResponsavel] = useState('')
  const [probabilidade, setProbabilidade] = useState<number | null>(null)
  const [impacto, setImpacto] = useState<number | null>(null)

  const [acoesDialog, setAcoesDialog] = useState(false)
  const [riscoAcoes, setRiscoAcoes] = useState<RiscoParceria | null>(null)
  const [acoes, setAcoes] = useState<AcaoMitigacao[]>([])
  const [acaoEditando, setAcaoEditando] = useState<AcaoMitigacao | null>(null)
  const [acaoDescricao, setAcaoDescricao] = useState('')
  const [acaoResponsavel, setAcaoResponsavel] = useState('')
  const [acaoPrazo, setAcaoPrazo] = useState('')
  const [acaoStatus, setAcaoStatus] = useState<StatusAcaoMitigacao>('PENDENTE')

  const [lancamentoDialog, setLancamentoDialog] = useState(false)
  const [lancamentoEditando, setLancamentoEditando] = useState<LancamentoFinanceiro | null>(null)
  const [lancamentoDescricao, setLancamentoDescricao] = useState('')
  const [lancamentoValor, setLancamentoValor] = useState('')
  const [lancamentoTipo, setLancamentoTipo] = useState<TipoLancamentoFinanceiro>('DESPESA')
  const [lancamentoData, setLancamentoData] = useState('')
  const [valorOrcado, setValorOrcado] = useState('0')

  const carregar = useCallback(async (id: string) => {
    if (!id) return
    setLoading(true)
    try {
      const [listaRiscos, listaLancamentos, resumo] = await Promise.all([
        gestaoParceriaService.listarRiscos(id),
        gestaoParceriaService.listarLancamentos(id),
        gestaoParceriaService.obterPrestacaoContas(id),
      ])
      setRiscos(listaRiscos)
      setLancamentos(listaLancamentos)
      setPrestacao(resumo)
      setValorOrcado(String(resumo.valorOrcado))
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setLoading(false)
    }
  }, [toast])

  useEffect(() => {
    projetoService.listarParcerias()
      .then((items) => {
        setParcerias(items)
        if (items.length) setParceriaId(items[0].id)
      })
      .catch((error) => toast.error(parseApiError(error).message))
  }, [toast])

  useEffect(() => { void carregar(parceriaId) }, [parceriaId, carregar])

  const abrirRisco = (risco?: RiscoParceria) => {
    setRiscoEditando(risco ?? null)
    setRiscoDescricao(risco?.descricao ?? '')
    setRiscoResponsavel(risco?.responsavel ?? '')
    setProbabilidade(risco?.probabilidade ?? null)
    setImpacto(risco?.impacto ?? null)
    setRiscoDialog(true)
  }

  const salvarRisco = async (event: FormEvent) => {
    event.preventDefault()
    if (!parceriaId || probabilidade === null || impacto === null) return
    const payload: RiscoParceriaPayload = {
      descricao: riscoDescricao.trim(),
      responsavel: riscoResponsavel.trim(),
      probabilidade,
      impacto,
    }
    setSaving(true)
    try {
      if (riscoEditando) await gestaoParceriaService.atualizarRisco(parceriaId, riscoEditando.id, payload)
      else await gestaoParceriaService.criarRisco(parceriaId, payload)
      toast.success('Risco salvo.')
      setRiscoDialog(false)
      await carregar(parceriaId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  const excluirRisco = async (risco: RiscoParceria) => {
    if (!window.confirm(`Excluir o risco “${risco.descricao}” e suas ações de mitigação?`)) return
    try {
      await gestaoParceriaService.excluirRisco(parceriaId, risco.id)
      toast.success('Risco excluído.')
      await carregar(parceriaId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }

  const abrirAcoes = (risco: RiscoParceria) => {
    setRiscoAcoes(risco)
    setAcoes(risco.acoes)
    setAcaoEditando(null)
    setAcaoDescricao('')
    setAcaoResponsavel('')
    setAcaoPrazo('')
    setAcaoStatus('PENDENTE')
    setAcoesDialog(true)
  }

  const editarAcao = (acao: AcaoMitigacao) => {
    setAcaoEditando(acao)
    setAcaoDescricao(acao.descricao)
    setAcaoResponsavel(acao.responsavel)
    setAcaoPrazo(acao.prazo)
    setAcaoStatus(acao.status)
  }

  const salvarAcao = async (event: FormEvent) => {
    event.preventDefault()
    if (!riscoAcoes) return
    const payload: AcaoMitigacaoPayload = {
      descricao: acaoDescricao.trim(),
      responsavel: acaoResponsavel.trim(),
      prazo: acaoPrazo,
      status: acaoStatus,
    }
    setSaving(true)
    try {
      if (acaoEditando) {
        await gestaoParceriaService.atualizarAcao(parceriaId, riscoAcoes.id, acaoEditando.id, payload)
      } else {
        await gestaoParceriaService.criarAcao(parceriaId, riscoAcoes.id, payload)
      }
      const atualizados = await gestaoParceriaService.listarRiscos(parceriaId)
      const riscoAtualizado = atualizados.find((item) => item.id === riscoAcoes.id)
      setRiscos(atualizados)
      setAcoes(riscoAtualizado?.acoes ?? [])
      setRiscoAcoes(riscoAtualizado ?? riscoAcoes)
      setAcaoEditando(null)
      setAcaoDescricao('')
      setAcaoResponsavel('')
      setAcaoPrazo('')
      setAcaoStatus('PENDENTE')
      toast.success('Ação de mitigação salva.')
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  const excluirAcao = async (acao: AcaoMitigacao) => {
    if (!riscoAcoes || !window.confirm(`Excluir a ação “${acao.descricao}”?`)) return
    try {
      await gestaoParceriaService.excluirAcao(parceriaId, riscoAcoes.id, acao.id)
      const atualizados = await gestaoParceriaService.listarRiscos(parceriaId)
      const riscoAtualizado = atualizados.find((item) => item.id === riscoAcoes.id)
      setRiscos(atualizados)
      setAcoes(riscoAtualizado?.acoes ?? [])
      setRiscoAcoes(riscoAtualizado ?? riscoAcoes)
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }

  const abrirLancamento = (lancamento?: LancamentoFinanceiro) => {
    setLancamentoEditando(lancamento ?? null)
    setLancamentoDescricao(lancamento?.descricao ?? '')
    setLancamentoValor(lancamento ? String(lancamento.valor) : '')
    setLancamentoTipo(lancamento?.tipo ?? 'DESPESA')
    setLancamentoData(lancamento?.dataLancamento ?? new Date().toISOString().slice(0, 10))
    setLancamentoDialog(true)
  }

  const salvarLancamento = async (event: FormEvent) => {
    event.preventDefault()
    const valor = Number(lancamentoValor)
    if (!parceriaId || !Number.isFinite(valor) || valor <= 0) return
    const payload: LancamentoFinanceiroPayload = {
      descricao: lancamentoDescricao.trim(),
      valor,
      tipo: lancamentoTipo,
      dataLancamento: lancamentoData,
    }
    setSaving(true)
    try {
      if (lancamentoEditando) {
        await gestaoParceriaService.atualizarLancamento(parceriaId, lancamentoEditando.id, payload)
      } else {
        await gestaoParceriaService.criarLancamento(parceriaId, payload)
      }
      toast.success('Lançamento financeiro salvo.')
      setLancamentoDialog(false)
      await carregar(parceriaId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  const excluirLancamento = async (lancamento: LancamentoFinanceiro) => {
    if (!window.confirm(`Excluir o lançamento “${lancamento.descricao}”?`)) return
    try {
      await gestaoParceriaService.excluirLancamento(parceriaId, lancamento.id)
      toast.success('Lançamento excluído.')
      await carregar(parceriaId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }

  const salvarOrcamento = async (event: FormEvent) => {
    event.preventDefault()
    const valor = Number(valorOrcado)
    if (!Number.isFinite(valor) || valor < 0) return
    setSaving(true)
    try {
      await gestaoParceriaService.salvarOrcamento(parceriaId, valor)
      toast.success('Orçamento atualizado.')
      await carregar(parceriaId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  const numeroOptions = [1, 2, 3, 4, 5].map((value) => ({ label: `${value}`, value }))

  return <div className="flex flex-col gap-5">
    <div className="flex flex-wrap items-center justify-between gap-3">
      <div>
        <h1 className="text-2xl font-bold">Riscos e prestação de contas</h1>
        <p className="mt-1 text-sm text-zinc-500">Acompanhe riscos, ações de mitigação, orçamento e movimentações da parceria.</p>
      </div>
      <Dropdown value={parceriaId || null} options={parcerias} optionLabel="nome" optionValue="id"
        onChange={(event) => setParceriaId(event.value ?? '')} placeholder="Selecione a parceria"
        className="min-w-64" aria-label="Parceria" />
    </div>

    {parceriaId && <>
      <section className="rounded-xl border border-zinc-200 bg-white p-4">
        <div className="mb-3 flex flex-wrap items-center justify-between gap-3">
          <div><h2 className="text-lg font-semibold">Orçamento da parceria</h2>
            <p className="text-xs text-zinc-500">Executado = despesas registradas; receitas são apresentadas separadamente.</p></div>
          <form onSubmit={salvarOrcamento} className="flex items-center gap-2">
            <label htmlFor="valor-orcado" className="text-sm">Valor orçado</label>
            <InputText id="valor-orcado" type="number" min="0" step="0.01" value={valorOrcado}
              onChange={(event) => setValorOrcado(event.target.value)} required className="w-36" />
            <Button type="submit" label="Salvar orçamento" loading={saving} />
          </form>
        </div>
        <div className="grid gap-3 sm:grid-cols-3">
          <div className="rounded-lg bg-zinc-50 p-3"><span className="text-sm text-zinc-500">Orçado</span>
            <p className="mt-1 text-xl font-semibold">{moeda(prestacao?.valorOrcado ?? 0)}</p></div>
          <div className="rounded-lg bg-zinc-50 p-3"><span className="text-sm text-zinc-500">Executado (despesas)</span>
            <p className="mt-1 text-xl font-semibold">{moeda(prestacao?.valorExecutado ?? 0)}</p></div>
          <div className="rounded-lg bg-zinc-50 p-3"><span className="text-sm text-zinc-500">Saldo (orçado − executado)</span>
            <p className="mt-1 text-xl font-semibold">{moeda(prestacao?.saldo ?? 0)}</p></div>
        </div>
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-2">
        <div className="flex items-start justify-between gap-3 p-3">
          <div><h2 className="text-lg font-semibold">Riscos</h2>
            <p className="text-xs text-zinc-500">Probabilidade e impacto: escala de 1 (muito baixo) a 5 (muito alto). Pontuação = probabilidade × impacto; 1–4 baixa, 5–9 moderada, 10–16 alta, 17–25 crítica.</p></div>
          <Button icon="pi pi-plus" label="Novo risco" onClick={() => abrirRisco()} />
        </div>
        <DataTable value={riscos} loading={loading} dataKey="id" paginator rows={8} emptyMessage="Nenhum risco cadastrado.">
          <Column field="descricao" header="Risco" />
          <Column field="responsavel" header="Responsável" />
          <Column header="Prob. × impacto" body={(item: RiscoParceria) => `${item.probabilidade} × ${item.impacto} = ${item.pontuacao}`} />
          <Column header="Criticidade" body={(item: RiscoParceria) => criticidadeLabel[item.criticidade]} />
          <Column header="Ações" body={(item: RiscoParceria) => <Button text label={`Mitigações (${item.acoes.length})`}
            icon="pi pi-list" onClick={() => abrirAcoes(item)} />} />
          <Column header="Gerenciar" body={(item: RiscoParceria) => <div className="flex gap-1">
            <Button text icon="pi pi-pencil" aria-label="Editar risco" onClick={() => abrirRisco(item)} />
            <Button text severity="danger" icon="pi pi-trash" aria-label="Excluir risco" onClick={() => void excluirRisco(item)} />
          </div>} />
        </DataTable>
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-2">
        <div className="flex items-center justify-between p-3">
          <div><h2 className="text-lg font-semibold">Prestação de contas consolidada</h2>
            <p className="text-xs text-zinc-500">Receitas e despesas classificadas por tipo e data.</p></div>
          <Button icon="pi pi-plus" label="Novo lançamento" onClick={() => abrirLancamento()} />
        </div>
        <div className="mb-2 flex gap-6 px-3 text-sm text-zinc-600">
          <span>Receitas: <strong>{moeda(prestacao?.totalReceitas ?? 0)}</strong></span>
          <span>Despesas: <strong>{moeda(prestacao?.valorExecutado ?? 0)}</strong></span>
        </div>
        <DataTable value={lancamentos} loading={loading} dataKey="id" paginator rows={8} emptyMessage="Nenhum lançamento registrado.">
          <Column field="dataLancamento" header="Data" />
          <Column field="descricao" header="Descrição" />
          <Column header="Tipo" body={(item: LancamentoFinanceiro) => item.tipo === 'RECEITA' ? 'Receita' : 'Despesa'} />
          <Column header="Valor" body={(item: LancamentoFinanceiro) => moeda(item.valor)} />
          <Column header="Gerenciar" body={(item: LancamentoFinanceiro) => <div className="flex gap-1">
            <Button text icon="pi pi-pencil" aria-label="Editar lançamento" onClick={() => abrirLancamento(item)} />
            <Button text severity="danger" icon="pi pi-trash" aria-label="Excluir lançamento" onClick={() => void excluirLancamento(item)} />
          </div>} />
        </DataTable>
      </section>
    </>}

    <Dialog header={riscoEditando ? 'Editar risco' : 'Novo risco'} visible={riscoDialog}
      onHide={() => setRiscoDialog(false)} style={{ width: '38rem', maxWidth: '95vw' }}>
      <form onSubmit={salvarRisco} className="flex flex-col gap-4">
        <label className="flex flex-col gap-1 text-sm">Descrição
          <InputTextarea value={riscoDescricao} onChange={(event) => setRiscoDescricao(event.target.value)}
            rows={3} maxLength={4000} required /></label>
        <label className="flex flex-col gap-1 text-sm">Responsável
          <InputText value={riscoResponsavel} onChange={(event) => setRiscoResponsavel(event.target.value)}
            maxLength={150} required /></label>
        <div className="grid gap-3 sm:grid-cols-2">
          <label className="flex flex-col gap-1 text-sm">Probabilidade (1–5)
            <Dropdown value={probabilidade} options={numeroOptions} onChange={(event) => setProbabilidade(event.value)}
              placeholder="Selecione" required /></label>
          <label className="flex flex-col gap-1 text-sm">Impacto (1–5)
            <Dropdown value={impacto} options={numeroOptions} onChange={(event) => setImpacto(event.value)}
              placeholder="Selecione" required /></label>
        </div>
        <div className="flex justify-end"><Button type="submit" label="Salvar risco" loading={saving} /></div>
      </form>
    </Dialog>

    <Dialog header={`Ações de mitigação — ${riscoAcoes?.descricao ?? ''}`} visible={acoesDialog}
      onHide={() => setAcoesDialog(false)} style={{ width: '58rem', maxWidth: '95vw' }}>
      <DataTable value={acoes} dataKey="id" emptyMessage="Nenhuma ação cadastrada.">
        <Column field="descricao" header="Ação" />
        <Column field="responsavel" header="Responsável" />
        <Column field="prazo" header="Prazo" />
        <Column header="Status" body={(item: AcaoMitigacao) => statusAcoes.find((status) => status.value === item.status)?.label} />
        <Column header="Gerenciar" body={(item: AcaoMitigacao) => <div className="flex gap-1">
          <Button text icon="pi pi-pencil" aria-label="Editar ação" onClick={() => editarAcao(item)} />
          <Button text severity="danger" icon="pi pi-trash" aria-label="Excluir ação" onClick={() => void excluirAcao(item)} />
        </div>} />
      </DataTable>
      <form onSubmit={salvarAcao} className="mt-5 grid gap-3 border-t border-zinc-200 pt-4 sm:grid-cols-2">
        <label className="flex flex-col gap-1 text-sm sm:col-span-2">{acaoEditando ? 'Editar ação' : 'Nova ação'}
          <InputTextarea value={acaoDescricao} onChange={(event) => setAcaoDescricao(event.target.value)}
            rows={2} maxLength={4000} required /></label>
        <label className="flex flex-col gap-1 text-sm">Responsável
          <InputText value={acaoResponsavel} onChange={(event) => setAcaoResponsavel(event.target.value)}
            maxLength={150} required /></label>
        <label className="flex flex-col gap-1 text-sm">Prazo
          <input type="date" value={acaoPrazo} onChange={(event) => setAcaoPrazo(event.target.value)} required
            className="rounded-md border border-zinc-300 px-3 py-2" /></label>
        <label className="flex flex-col gap-1 text-sm">Status
          <Dropdown value={acaoStatus} options={statusAcoes} onChange={(event) => setAcaoStatus(event.value)}
            optionLabel="label" optionValue="value" /></label>
        <div className="flex items-end justify-end gap-2">
          {acaoEditando && <Button type="button" label="Cancelar edição" text onClick={() => {
            setAcaoEditando(null); setAcaoDescricao(''); setAcaoResponsavel(''); setAcaoPrazo(''); setAcaoStatus('PENDENTE')
          }} />}
          <Button type="submit" label={acaoEditando ? 'Atualizar ação' : 'Adicionar ação'} loading={saving} />
        </div>
      </form>
    </Dialog>

    <Dialog header={lancamentoEditando ? 'Editar lançamento' : 'Novo lançamento'} visible={lancamentoDialog}
      onHide={() => setLancamentoDialog(false)} style={{ width: '36rem', maxWidth: '95vw' }}>
      <form onSubmit={salvarLancamento} className="flex flex-col gap-4">
        <label className="flex flex-col gap-1 text-sm">Descrição
          <InputText value={lancamentoDescricao} onChange={(event) => setLancamentoDescricao(event.target.value)}
            maxLength={300} required /></label>
        <div className="grid gap-3 sm:grid-cols-3">
          <label className="flex flex-col gap-1 text-sm">Valor
            <InputText type="number" min="0.01" step="0.01" value={lancamentoValor}
              onChange={(event) => setLancamentoValor(event.target.value)} required /></label>
          <label className="flex flex-col gap-1 text-sm">Tipo
            <Dropdown value={lancamentoTipo} options={tiposLancamento} optionLabel="label" optionValue="value"
              onChange={(event) => setLancamentoTipo(event.value)} /></label>
          <label className="flex flex-col gap-1 text-sm">Data
            <input type="date" value={lancamentoData} onChange={(event) => setLancamentoData(event.target.value)}
              required className="rounded-md border border-zinc-300 px-3 py-2" /></label>
        </div>
        <div className="flex justify-end"><Button type="submit" label="Salvar lançamento" loading={saving} /></div>
      </form>
    </Dialog>
  </div>
}
