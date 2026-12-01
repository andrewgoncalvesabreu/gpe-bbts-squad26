import { useEffect, useState, type FormEvent } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import { useToast } from '../../components/common/toastContext'
import { atividadeProjetoService } from '../../services/atividadeProjetoService'
import { projetoService } from '../../services/projetoService'
import type { Projeto } from '../../types/projeto'
import type { AtividadeProjeto, AtividadeProjetoPayload } from '../../types/monitoramento'
import { parseApiError } from '../../utils/apiError'

const EMPTY_FORM: AtividadeProjetoPayload = {
  titulo: '',
  descricao: '',
  dataInicio: '',
  status: 'PENDENTE',
}

const STATUS_OPTIONS = [
  { label: 'Pendente', value: 'PENDENTE' },
  { label: 'Em andamento', value: 'EM_ANDAMENTO' },
  { label: 'Concluída', value: 'CONCLUIDA' },
  { label: 'Cancelada', value: 'CANCELADA' },
]

const STATUS_STYLE: Record<string, string> = {
  PENDENTE: 'bg-zinc-100 text-zinc-700',
  EM_ANDAMENTO: 'bg-sky-100 text-sky-800',
  CONCLUIDA: 'bg-emerald-100 text-emerald-800',
  CANCELADA: 'bg-red-100 text-red-800',
}

export default function AtividadesProjetoPage() {
  const toast = useToast()
  const [projetos, setProjetos] = useState<Projeto[]>([])
  const [projetoId, setProjetoId] = useState<string | null>(null)
  const [atividade, setAtividade] = useState<AtividadeProjetoPayload>(EMPTY_FORM)
  const [editando, setEditando] = useState<string | null>(null)
  const [itens, setItens] = useState<AtividadeProjeto[]>([])
  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [carregada, setCarregada] = useState(false)

  useEffect(() => {
    let active = true
    projetoService.listar()
      .then((lista) => {
        if (!active) return
        setProjetos(lista)
        if (lista[0]) setProjetoId((current) => current ?? lista[0].id)
      })
      .catch((error: unknown) => {
        if (active) toast.error(parseApiError(error).message)
      })
    return () => { active = false }
  }, [toast])

  async function carregarProjetos() {
    try {
      const lista = await projetoService.listar()
      setProjetos(lista)
      if (!projetoId && lista[0]) setProjetoId(lista[0].id)
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }

  async function carregar(id = projetoId) {
    if (!id) {
      toast.error('Selecione um projeto para consultar as atividades.')
      return
    }
    setLoading(true)
    try {
      setItens(await atividadeProjetoService.listar(id))
      setCarregada(true)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setLoading(false)
    }
  }

  async function salvar(event: FormEvent) {
    event.preventDefault()
    if (!projetoId) return
    setSaving(true)
    try {
      const payload = {
        ...atividade,
        titulo: atividade.titulo.trim(),
        descricao: atividade.descricao.trim(),
        responsavel: atividade.responsavel?.trim() || undefined,
        dataFim: atividade.dataFim || undefined,
      }
      if (editando) {
        await atividadeProjetoService.atualizar(projetoId, editando, payload)
        toast.success('Atividade atualizada.')
      } else {
        await atividadeProjetoService.criar(projetoId, payload)
        toast.success('Atividade registrada.')
      }
      setAtividade(EMPTY_FORM)
      setEditando(null)
      await carregar(projetoId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  async function excluir(id: string) {
    if (!projetoId) return
    try {
      await atividadeProjetoService.excluir(projetoId, id)
      toast.success('Atividade removida.')
      await carregar(projetoId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }

  const editar = (item: AtividadeProjeto) => {
    setEditando(item.id)
    setAtividade({
      titulo: item.titulo,
      descricao: item.descricao,
      responsavel: item.responsavel ?? '',
      dataInicio: item.dataInicio,
      dataFim: item.dataFim ?? '',
      status: item.status,
    })
  }

  const limparFormulario = () => {
    setEditando(null)
    setAtividade(EMPTY_FORM)
  }

  return (
    <div className="mx-auto flex w-full max-w-6xl flex-col gap-6">
      <header>
        <p className="text-sm font-medium text-zinc-500">Projetos e execução</p>
        <h1 className="mt-1 text-2xl font-bold text-zinc-900">Atividades do projeto</h1>
        <p className="mt-1 text-sm text-zinc-600">Registre ações e acompanhe o andamento da execução do projeto.</p>
      </header>

      <section className="rounded-xl border border-zinc-200 bg-white p-5 shadow-sm">
        <div className="grid gap-4 md:grid-cols-[minmax(0,1fr)_auto_auto] md:items-end">
          <div className="flex flex-col gap-1">
            <label htmlFor="atividade-projeto" className="text-sm font-medium text-zinc-800">Projeto</label>
            <Dropdown
              inputId="atividade-projeto"
              value={projetoId}
              options={projetos.map((projeto) => ({ label: `${projeto.nome} · ${projeto.parceriaNome}`, value: projeto.id }))}
              onChange={(event) => {
                setProjetoId(event.value)
                setItens([])
                setCarregada(false)
                limparFormulario()
              }}
              placeholder="Selecione um projeto"
              filter
              showClear
              className="w-full"
            />
          </div>
          <Button type="button" label="Atualizar projetos" icon="pi pi-refresh" outlined onClick={() => void carregarProjetos()} />
          <Button type="button" label="Carregar atividades" icon="pi pi-search" loading={loading}
            disabled={!projetoId} onClick={() => void carregar()} />
        </div>
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-5 shadow-sm">
        <div className="mb-4">
          <h2 className="text-lg font-semibold text-zinc-900">{editando ? 'Editar atividade' : 'Registrar atividade'}</h2>
          <p className="mt-1 text-sm text-zinc-500">Preencha a descrição e a data para acompanhar a atividade.</p>
        </div>
        <form onSubmit={salvar} className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
          <div className="flex flex-col gap-1">
            <label htmlFor="atividade-titulo" className="text-sm font-medium text-zinc-800">Título <span className="text-red-600">*</span></label>
            <InputText id="atividade-titulo" required maxLength={200} value={atividade.titulo}
              onChange={(event) => setAtividade({ ...atividade, titulo: event.target.value })} />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="atividade-responsavel" className="text-sm font-medium text-zinc-800">Responsável</label>
            <InputText id="atividade-responsavel" maxLength={100} value={atividade.responsavel ?? ''}
              onChange={(event) => setAtividade({ ...atividade, responsavel: event.target.value })} />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="atividade-status" className="text-sm font-medium text-zinc-800">Status</label>
            <Dropdown inputId="atividade-status" value={atividade.status} options={STATUS_OPTIONS}
              onChange={(event) => setAtividade({ ...atividade, status: event.value })} />
          </div>
          <div className="flex flex-col gap-1 md:col-span-2 xl:col-span-3">
            <label htmlFor="atividade-descricao" className="text-sm font-medium text-zinc-800">Descrição <span className="text-red-600">*</span></label>
            <InputTextarea id="atividade-descricao" required rows={3} maxLength={5000} value={atividade.descricao}
              onChange={(event) => setAtividade({ ...atividade, descricao: event.target.value })} autoResize />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="atividade-data" className="text-sm font-medium text-zinc-800">Data <span className="text-red-600">*</span></label>
            <InputText id="atividade-data" required type="date" value={atividade.dataInicio}
              onChange={(event) => setAtividade({ ...atividade, dataInicio: event.target.value })} />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="atividade-fim" className="text-sm font-medium text-zinc-800">Data final</label>
            <InputText id="atividade-fim" type="date" min={atividade.dataInicio}
              value={atividade.dataFim ?? ''} onChange={(event) => setAtividade({ ...atividade, dataFim: event.target.value })} />
          </div>
          <div className="flex flex-wrap items-end justify-end gap-2 md:col-span-2 xl:col-span-1">
            {editando && <Button type="button" label="Cancelar" text onClick={limparFormulario} />}
            <Button type="submit" icon={editando ? 'pi pi-check' : 'pi pi-plus'}
              label={editando ? 'Salvar alterações' : 'Registrar atividade'} loading={saving}
              disabled={!projetoId} />
          </div>
        </form>
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-4 shadow-sm">
        <div className="mb-3 flex flex-wrap items-center justify-between gap-2 px-1">
          <div>
            <h2 className="text-lg font-semibold text-zinc-900">Atividades registradas</h2>
            <p className="text-sm text-zinc-500">{projetos.find((item) => item.id === projetoId)?.nome ?? 'Selecione um projeto para consultar.'}</p>
          </div>
          {carregada && <span className="rounded-full bg-zinc-100 px-3 py-1 text-xs font-medium text-zinc-600">{itens.length} atividades</span>}
        </div>
        <DataTable value={itens} loading={loading} dataKey="id" emptyMessage="Nenhuma atividade registrada para este projeto.">
          <Column field="titulo" header="Atividade" />
          <Column field="descricao" header="Descrição" />
          <Column field="responsavel" header="Responsável" body={(item: AtividadeProjeto) => item.responsavel || '—'} />
          <Column field="dataInicio" header="Data" />
          <Column header="Status" body={(item: AtividadeProjeto) => (
            <span className={`rounded-full px-2.5 py-1 text-xs font-medium ${STATUS_STYLE[item.status] ?? STATUS_STYLE.PENDENTE}`}>
              {STATUS_OPTIONS.find((option) => option.value === item.status)?.label ?? item.status}
            </span>
          )} />
          <Column header="Ações" body={(item: AtividadeProjeto) => (
            <div className="flex gap-1">
              <Button type="button" icon="pi pi-pencil" text rounded aria-label={`Editar ${item.titulo}`} onClick={() => editar(item)} />
              <Button type="button" icon="pi pi-trash" text rounded severity="danger" aria-label={`Excluir ${item.titulo}`} onClick={() => void excluir(item.id)} />
            </div>
          )} />
        </DataTable>
      </section>
    </div>
  )
}
