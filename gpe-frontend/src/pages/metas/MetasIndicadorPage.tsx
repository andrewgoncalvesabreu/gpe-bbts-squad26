import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { useToast } from '../../components/common/toastContext'
import { metaIndicadorService } from '../../services/metaIndicadorService'
import { indicadorService } from '../../services/indicadorService'
import type { Indicador, MetaIndicador } from '../../types/monitoramento'
import { parseApiError } from '../../utils/apiError'

const EMPTY_FORM = {
  nome: '',
  valorAlvo: '',
  dataInicio: '',
  dataFim: '',
}

const numero = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 2 })

export default function MetasIndicadorPage() {
  const toast = useToast()
  const [indicadores, setIndicadores] = useState<Indicador[]>([])
  const [indicadorId, setIndicadorId] = useState<string | null>(null)
  const [metas, setMetas] = useState<MetaIndicador[]>([])
  const [form, setForm] = useState(EMPTY_FORM)
  const [editando, setEditando] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  const carregarMetas = useCallback(async (id: string) => {
    try {
      setMetas(await metaIndicadorService.listar(id))
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }, [toast])

  useEffect(() => {
    let active = true
    indicadorService.listar()
      .then((lista) => {
        if (!active) return
        setIndicadores(lista)
        if (lista[0]) setIndicadorId(lista[0].id)
      })
      .catch((error: unknown) => {
        if (active) toast.error(parseApiError(error).message)
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => { active = false }
  }, [toast])

  useEffect(() => {
    if (indicadorId) void carregarMetas(indicadorId)
  }, [indicadorId, carregarMetas])

  const limparFormulario = () => {
    setForm(EMPTY_FORM)
    setEditando(null)
  }

  const salvar = async (event: FormEvent) => {
    event.preventDefault()
    if (!indicadorId) return
    if (form.dataFim < form.dataInicio) {
      toast.error('A data final da meta não pode ser anterior à data inicial.')
      return
    }

    setSaving(true)
    try {
      const payload = {
        nome: form.nome.trim(),
        valorAlvo: Number(form.valorAlvo),
        dataInicio: form.dataInicio,
        dataFim: form.dataFim,
      }
      if (editando) {
        await metaIndicadorService.atualizar(indicadorId, editando, payload)
        toast.success('Meta atualizada.')
      } else {
        await metaIndicadorService.criar(indicadorId, payload)
        toast.success('Meta cadastrada.')
      }
      limparFormulario()
      await carregarMetas(indicadorId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  const excluir = async (id: string) => {
    if (!indicadorId) return
    try {
      await metaIndicadorService.excluir(indicadorId, id)
      toast.success('Meta removida.')
      await carregarMetas(indicadorId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }

  const editar = (meta: MetaIndicador) => {
    setEditando(meta.id)
    setForm({
      nome: meta.nome,
      valorAlvo: String(meta.valorAlvo),
      dataInicio: meta.dataInicio,
      dataFim: meta.dataFim,
    })
  }

  const indicadorSelecionado = indicadores.find((item) => item.id === indicadorId)

  return (
    <div className="mx-auto flex w-full max-w-6xl flex-col gap-6">
      <header>
        <p className="text-sm font-medium text-zinc-500">Indicadores e resultados</p>
        <h1 className="mt-1 text-2xl font-bold text-zinc-900">Metas de indicadores</h1>
        <p className="mt-1 text-sm text-zinc-600">Defina valores esperados e acompanhe o atingimento de cada meta.</p>
      </header>

      <section className="rounded-xl border border-zinc-200 bg-white p-5 shadow-sm">
        <div className="grid gap-4 md:grid-cols-[minmax(0,1fr)_auto] md:items-end">
          <div className="flex flex-col gap-1">
            <label htmlFor="meta-indicador" className="text-sm font-medium text-zinc-800">Indicador</label>
            <Dropdown
              inputId="meta-indicador"
              value={indicadorId}
              options={indicadores.map((item) => ({ label: item.nome, value: item.id }))}
              onChange={(event) => {
                setIndicadorId(event.value)
                if (!event.value) setMetas([])
                limparFormulario()
              }}
              placeholder="Selecione um indicador"
              filter
              showClear
              disabled={loading}
              className="w-full"
            />
          </div>
          <Button
            type="button"
            icon="pi pi-refresh"
            label="Atualizar metas"
            outlined
            disabled={!indicadorId}
            loading={loading}
            onClick={() => indicadorId && void carregarMetas(indicadorId)}
          />
        </div>
        {indicadorSelecionado && (
          <div className="mt-4 flex flex-wrap gap-x-6 gap-y-2 border-t border-zinc-100 pt-4 text-sm text-zinc-600">
            <span>Valor atual: <strong className="text-zinc-900">
              {indicadorSelecionado.valorApurado === null
                ? 'Ainda não apurado'
                : `${numero.format(indicadorSelecionado.valorApurado)} ${indicadorSelecionado.unidade}`}
            </strong></span>
            <span>Apuração: <strong className="text-zinc-900">{indicadorSelecionado.operacaoApuracao}</strong></span>
          </div>
        )}
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-5 shadow-sm">
        <div className="mb-4">
          <h2 className="text-lg font-semibold text-zinc-900">{editando ? 'Editar meta' : 'Cadastrar meta'}</h2>
          <p className="mt-1 text-sm text-zinc-500">O valor-alvo deve ser positivo e o período precisa ser válido.</p>
        </div>
        <form onSubmit={salvar} className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">
          <div className="flex flex-col gap-1">
            <label htmlFor="meta-nome" className="text-sm font-medium text-zinc-800">Nome da meta <span className="text-red-600">*</span></label>
            <InputText id="meta-nome" required maxLength={200} value={form.nome}
              onChange={(event) => setForm({ ...form, nome: event.target.value })} placeholder="Ex.: Entregas concluídas" />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="meta-alvo" className="text-sm font-medium text-zinc-800">Valor esperado <span className="text-red-600">*</span></label>
            <InputText id="meta-alvo" required min="0.0001" step="0.0001" type="number" value={form.valorAlvo}
              onChange={(event) => setForm({ ...form, valorAlvo: event.target.value })} placeholder="Informe o valor" />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="meta-inicio" className="text-sm font-medium text-zinc-800">Data inicial <span className="text-red-600">*</span></label>
            <InputText id="meta-inicio" required type="date" value={form.dataInicio}
              onChange={(event) => setForm({ ...form, dataInicio: event.target.value })} />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="meta-fim" className="text-sm font-medium text-zinc-800">Data final <span className="text-red-600">*</span></label>
            <InputText id="meta-fim" required type="date" value={form.dataFim}
              onChange={(event) => setForm({ ...form, dataFim: event.target.value })} />
          </div>
          <div className="flex flex-wrap justify-end gap-2 md:col-span-2 xl:col-span-4">
            {editando && <Button type="button" label="Cancelar" text onClick={limparFormulario} />}
            <Button type="submit" icon={editando ? 'pi pi-check' : 'pi pi-plus'}
              label={editando ? 'Salvar alterações' : 'Cadastrar meta'} loading={saving}
              disabled={!indicadorId} />
          </div>
        </form>
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-4 shadow-sm">
        <div className="mb-3 flex flex-wrap items-center justify-between gap-2 px-1">
          <div>
            <h2 className="text-lg font-semibold text-zinc-900">Metas cadastradas</h2>
            <p className="text-sm text-zinc-500">{indicadorSelecionado?.nome ?? 'Selecione um indicador para consultar suas metas.'}</p>
          </div>
          {indicadorId && <span className="rounded-full bg-zinc-100 px-3 py-1 text-xs font-medium text-zinc-600">{metas.length} metas</span>}
        </div>
        <DataTable value={metas} loading={loading} dataKey="id" emptyMessage="Nenhuma meta cadastrada para este indicador.">
          <Column field="nome" header="Meta" />
          <Column header="Esperado" body={(meta: MetaIndicador) => `${numero.format(meta.valorAlvo)} ${indicadorSelecionado?.unidade ?? ''}`} />
          <Column header="Atual" body={() => indicadorSelecionado?.valorApurado === null || indicadorSelecionado?.valorApurado === undefined
            ? 'Não apurado'
            : `${numero.format(indicadorSelecionado.valorApurado)} ${indicadorSelecionado.unidade}`} />
          <Column header="Atingimento" body={(meta: MetaIndicador) => {
            const atual = indicadorSelecionado?.valorApurado
            if (atual === null || atual === undefined) {
              return <span className="rounded-full bg-zinc-100 px-2.5 py-1 text-xs font-medium text-zinc-600">Não apurada</span>
            }
            const atingida = atual >= meta.valorAlvo
            const percentual = meta.valorAlvo > 0 ? (atual / meta.valorAlvo) * 100 : null
            return (
              <span className={`rounded-full px-2.5 py-1 text-xs font-medium ${atingida ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'}`}>
                {percentual === null ? '' : `${numero.format(percentual)}% · `}{atingida ? 'Atingida' : 'Em andamento'}
              </span>
            )
          }} />
          <Column header="Período" body={(meta: MetaIndicador) => `${meta.dataInicio} a ${meta.dataFim}`} />
          <Column header="Ações" body={(meta: MetaIndicador) => (
            <div className="flex gap-1">
              <Button type="button" icon="pi pi-pencil" text rounded aria-label={`Editar ${meta.nome}`} onClick={() => editar(meta)} />
              <Button type="button" icon="pi pi-trash" text rounded severity="danger" aria-label={`Excluir ${meta.nome}`} onClick={() => void excluir(meta.id)} />
            </div>
          )} />
        </DataTable>
      </section>
    </div>
  )
}
