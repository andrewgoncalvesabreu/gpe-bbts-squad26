import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import { useToast } from '../../components/common/toastContext'
import { indicadorService } from '../../services/indicadorService'
import { medicaoIndicadorService } from '../../services/medicaoIndicadorService'
import type { Indicador, MedicaoIndicador } from '../../types/monitoramento'
import { parseApiError } from '../../utils/apiError'

const EMPTY_FORM = { valor: '', dataMedicao: '', observacao: '' }
const numero = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 4 })
const data = new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeZone: 'UTC' })

const OPERACAO_LABEL: Record<Indicador['operacaoApuracao'], string> = {
  SOMA: 'Soma',
  MEDIA: 'Média',
  CONTAGEM: 'Contagem',
}

export default function MedicoesIndicadorPage() {
  const toast = useToast()
  const [indicadores, setIndicadores] = useState<Indicador[]>([])
  const [indicadorId, setIndicadorId] = useState<string | null>(null)
  const [medicoes, setMedicoes] = useState<MedicaoIndicador[]>([])
  const [form, setForm] = useState(EMPTY_FORM)
  const [editando, setEditando] = useState<string | null>(null)
  const [loadingIndicadores, setLoadingIndicadores] = useState(true)
  const [loadingMedicoes, setLoadingMedicoes] = useState(true)
  const [saving, setSaving] = useState(false)

  const carregarMedicoes = useCallback(async (id: string) => {
    try {
      setMedicoes(await medicaoIndicadorService.listar(id))
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setLoadingMedicoes(false)
    }
  }, [toast])

  useEffect(() => {
    let active = true
    indicadorService.listar()
      .then((lista) => {
        if (!active) return
        setIndicadores(lista)
        if (lista[0]) setIndicadorId(lista[0].id)
        else setLoadingMedicoes(false)
      })
      .catch((error: unknown) => {
        if (active) {
          toast.error(parseApiError(error).message)
          setLoadingMedicoes(false)
        }
      })
      .finally(() => {
        if (active) setLoadingIndicadores(false)
      })
    return () => { active = false }
  }, [toast])

  useEffect(() => {
    if (indicadorId) void carregarMedicoes(indicadorId)
  }, [indicadorId, carregarMedicoes])

  const limparFormulario = () => {
    setForm(EMPTY_FORM)
    setEditando(null)
  }

  async function salvar(event: FormEvent) {
    event.preventDefault()
    if (!indicadorId) return
    const valor = Number(form.valor)
    if (!Number.isFinite(valor)) {
      toast.error('Informe um valor numérico válido.')
      return
    }
    setSaving(true)
    try {
      const payload = {
        valor,
        dataMedicao: form.dataMedicao,
        observacao: form.observacao.trim() || undefined,
      }
      if (editando) {
        await medicaoIndicadorService.atualizar(indicadorId, editando, payload)
        toast.success('Medição atualizada.')
      } else {
        await medicaoIndicadorService.criar(indicadorId, payload)
        toast.success('Medição registrada.')
      }
      limparFormulario()
      setLoadingMedicoes(true)
      await carregarMedicoes(indicadorId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  async function excluir(id: string) {
    if (!indicadorId) return
    try {
      await medicaoIndicadorService.excluir(indicadorId, id)
      toast.success('Medição removida.')
      setLoadingMedicoes(true)
      await carregarMedicoes(indicadorId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }

  const editar = (item: MedicaoIndicador) => {
    setEditando(item.id)
    setForm({
      valor: String(item.valor),
      dataMedicao: item.dataMedicao,
      observacao: item.observacao ?? '',
    })
  }

  const indicadorSelecionado = indicadores.find((item) => item.id === indicadorId)

  return (
    <div className="mx-auto flex w-full max-w-6xl flex-col gap-6">
      <header>
        <p className="text-sm font-medium text-zinc-500">Indicadores e resultados</p>
        <h1 className="mt-1 text-2xl font-bold text-zinc-900">Medições e apuração</h1>
        <p className="mt-1 text-sm text-zinc-600">Registre os valores medidos e acompanhe a apuração do indicador.</p>
      </header>

      <section className="rounded-xl border border-zinc-200 bg-white p-5 shadow-sm">
        <div className="grid gap-4 md:grid-cols-[minmax(0,1fr)_auto] md:items-end">
          <div className="flex flex-col gap-1">
            <label htmlFor="medicao-indicador" className="text-sm font-medium text-zinc-800">Indicador</label>
            <Dropdown
              inputId="medicao-indicador"
              value={indicadorId}
              options={indicadores.map((item) => ({ label: item.nome, value: item.id }))}
              onChange={(event) => {
                setIndicadorId(event.value)
                setLoadingMedicoes(Boolean(event.value))
                if (!event.value) setMedicoes([])
                limparFormulario()
              }}
              placeholder="Selecione um indicador"
              filter
              showClear
              disabled={loadingIndicadores}
              className="w-full"
            />
          </div>
          <Button type="button" icon="pi pi-refresh" label="Atualizar medições" outlined
            disabled={!indicadorId} loading={loadingMedicoes}
            onClick={() => {
              if (!indicadorId) return
              setLoadingMedicoes(true)
              void carregarMedicoes(indicadorId)
            }} />
        </div>
        {indicadorSelecionado && (
          <div className="mt-4 flex flex-wrap gap-x-8 gap-y-2 border-t border-zinc-100 pt-4 text-sm">
            <p><span className="text-zinc-500">Apuração: </span><strong className="text-zinc-800">{OPERACAO_LABEL[indicadorSelecionado.operacaoApuracao]}</strong></p>
            <p><span className="text-zinc-500">Unidade: </span><strong className="text-zinc-800">{indicadorSelecionado.unidade}</strong></p>
            <p><span className="text-zinc-500">Valor apurado: </span><strong className="text-zinc-900">
              {indicadorSelecionado.valorApurado === null ? 'Sem medições' : `${numero.format(indicadorSelecionado.valorApurado)} ${indicadorSelecionado.unidade}`}
            </strong></p>
          </div>
        )}
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-5 shadow-sm">
        <div className="mb-4">
          <h2 className="text-lg font-semibold text-zinc-900">{editando ? 'Editar medição' : 'Registrar medição'}</h2>
          <p className="mt-1 text-sm text-zinc-500">Informe o valor observado e a data correspondente.</p>
        </div>
        <form onSubmit={(event) => void salvar(event)} className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
          <div className="flex flex-col gap-1">
            <label htmlFor="medicao-valor" className="text-sm font-medium text-zinc-800">Valor numérico <span className="text-red-600">*</span></label>
            <InputText id="medicao-valor" required type="number" step="0.0001" value={form.valor}
              onChange={(event) => setForm({ ...form, valor: event.target.value })} />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="medicao-data" className="text-sm font-medium text-zinc-800">Data da medição <span className="text-red-600">*</span></label>
            <InputText id="medicao-data" required type="date" value={form.dataMedicao}
              onChange={(event) => setForm({ ...form, dataMedicao: event.target.value })} />
          </div>
          <div className="flex flex-col gap-1 md:col-span-2 xl:col-span-1">
            <label htmlFor="medicao-observacao" className="text-sm font-medium text-zinc-800">Observação</label>
            <InputTextarea id="medicao-observacao" rows={2} maxLength={1000} value={form.observacao}
              onChange={(event) => setForm({ ...form, observacao: event.target.value })} autoResize />
          </div>
          <div className="flex flex-wrap justify-end gap-2 md:col-span-2 xl:col-span-3">
            {editando && <Button type="button" label="Cancelar" text onClick={limparFormulario} />}
            <Button type="submit" icon={editando ? 'pi pi-check' : 'pi pi-plus'}
              label={editando ? 'Salvar alterações' : 'Registrar medição'} loading={saving}
              disabled={!indicadorId} />
          </div>
        </form>
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-4 shadow-sm">
        <div className="mb-3 flex flex-wrap items-center justify-between gap-2 px-1">
          <div>
            <h2 className="text-lg font-semibold text-zinc-900">Histórico de medições</h2>
            <p className="text-sm text-zinc-500">{indicadorSelecionado?.nome ?? 'Selecione um indicador para consultar.'}</p>
          </div>
          {indicadorId && <span className="rounded-full bg-zinc-100 px-3 py-1 text-xs font-medium text-zinc-600">{medicoes.length} medições</span>}
        </div>
        <DataTable value={medicoes} loading={loadingMedicoes} dataKey="id" emptyMessage="Nenhuma medição registrada para este indicador.">
          <Column field="dataMedicao" header="Data" body={(item: MedicaoIndicador) => data.format(new Date(`${item.dataMedicao}T00:00:00Z`))} />
          <Column field="valor" header="Valor" body={(item: MedicaoIndicador) => `${numero.format(item.valor)} ${indicadorSelecionado?.unidade ?? ''}`} />
          <Column field="observacao" header="Observação" body={(item: MedicaoIndicador) => item.observacao || '—'} />
          <Column header="Ações" body={(item: MedicaoIndicador) => (
            <div className="flex gap-1">
              <Button type="button" icon="pi pi-pencil" text rounded aria-label="Editar medição" onClick={() => editar(item)} />
              <Button type="button" icon="pi pi-trash" text rounded severity="danger" aria-label="Excluir medição" onClick={() => void excluir(item.id)} />
            </div>
          )} />
        </DataTable>
      </section>
    </div>
  )
}
