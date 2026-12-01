import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import { useToast } from '../../components/common/toastContext'
import { indicadorService } from '../../services/indicadorService'
import { projetoService } from '../../services/projetoService'
import type { Projeto, Parceria } from '../../types/projeto'
import type { Indicador, IndicadorPayload } from '../../types/monitoramento'
import { parseApiError } from '../../utils/apiError'

const EMPTY_FORM: IndicadorPayload = { nome: '', descricao: '', unidade: '', operacaoApuracao: 'SOMA' }

const OPERACAO_OPTIONS = [
  { label: 'Soma', value: 'SOMA' },
  { label: 'Média', value: 'MEDIA' },
  { label: 'Contagem', value: 'CONTAGEM' },
]

const numero = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 4 })

export default function IndicadoresPage() {
  const toast = useToast()
  const [itens, setItens] = useState<Indicador[]>([])
  const [parcerias, setParcerias] = useState<Parceria[]>([])
  const [projetos, setProjetos] = useState<Projeto[]>([])
  const [form, setForm] = useState<IndicadorPayload>(EMPTY_FORM)
  const [editando, setEditando] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  const carregar = useCallback(async () => {
    try {
      const [indicadores, parceriaLista, projetoLista] = await Promise.all([
        indicadorService.listar(),
        projetoService.listarParcerias(),
        projetoService.listar(),
      ])
      setItens(indicadores)
      setParcerias(parceriaLista)
      setProjetos(projetoLista)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setLoading(false)
    }
  }, [toast])

  useEffect(() => {
    void carregar()
  }, [carregar])

  const limparFormulario = () => {
    setForm(EMPTY_FORM)
    setEditando(null)
  }

  async function salvar(event: FormEvent) {
    event.preventDefault()
    const payload = {
      ...form,
      nome: form.nome.trim(),
      unidade: form.unidade.trim(),
      descricao: form.descricao?.trim() || undefined,
      parceriaId: form.parceriaId || undefined,
      projetoId: form.projetoId || undefined,
    }
    if (Boolean(payload.parceriaId) === Boolean(payload.projetoId)) {
      toast.error('Associe o indicador a uma parceria ou a um projeto, mas não aos dois.')
      return
    }

    setSaving(true)
    try {
      if (editando) {
        await indicadorService.atualizar(editando, payload)
        toast.success('Indicador atualizado.')
      } else {
        await indicadorService.criar(payload)
        toast.success('Indicador cadastrado.')
      }
      limparFormulario()
      setLoading(true)
      await carregar()
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  async function excluir(id: string) {
    try {
      await indicadorService.excluir(id)
      toast.success('Indicador removido.')
      setLoading(true)
      await carregar()
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }

  const editar = (item: Indicador) => {
    setEditando(item.id)
    setForm({
      nome: item.nome,
      descricao: item.descricao ?? '',
      unidade: item.unidade,
      operacaoApuracao: item.operacaoApuracao,
      parceriaId: item.parceriaId ?? '',
      projetoId: item.projetoId ?? '',
    })
  }

  const vinculo = (item: Indicador) => item.parceriaId
    ? parcerias.find((parceria) => parceria.id === item.parceriaId)?.nome ?? 'Parceria'
    : projetos.find((projeto) => projeto.id === item.projetoId)?.nome ?? 'Projeto'

  return (
    <div className="mx-auto flex w-full max-w-6xl flex-col gap-6">
      <header>
        <p className="text-sm font-medium text-zinc-500">Indicadores e resultados</p>
        <h1 className="mt-1 text-2xl font-bold text-zinc-900">Indicadores de desempenho</h1>
        <p className="mt-1 text-sm text-zinc-600">Cadastre indicadores vinculados a uma parceria ou projeto e escolha como apurá-los.</p>
      </header>

      <section className="rounded-xl border border-zinc-200 bg-white p-5 shadow-sm">
        <div className="mb-4">
          <h2 className="text-lg font-semibold text-zinc-900">{editando ? 'Editar indicador' : 'Cadastrar indicador'}</h2>
          <p className="mt-1 text-sm text-zinc-500">O indicador precisa pertencer a uma parceria ou a um projeto.</p>
        </div>
        <form onSubmit={(event) => void salvar(event)} className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
          <div className="flex flex-col gap-1">
            <label htmlFor="indicador-nome" className="text-sm font-medium text-zinc-800">Nome <span className="text-red-600">*</span></label>
            <InputText id="indicador-nome" required maxLength={200} value={form.nome}
              onChange={(event) => setForm({ ...form, nome: event.target.value })} placeholder="Ex.: Entregas concluídas" />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="indicador-unidade" className="text-sm font-medium text-zinc-800">Unidade de medida <span className="text-red-600">*</span></label>
            <InputText id="indicador-unidade" required maxLength={80} value={form.unidade}
              onChange={(event) => setForm({ ...form, unidade: event.target.value })} placeholder="Ex.: unidades, %, R$" />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="indicador-operacao" className="text-sm font-medium text-zinc-800">Forma de apuração <span className="text-red-600">*</span></label>
            <Dropdown inputId="indicador-operacao" value={form.operacaoApuracao} options={OPERACAO_OPTIONS}
              onChange={(event) => setForm({ ...form, operacaoApuracao: event.value })} />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="indicador-parceria" className="text-sm font-medium text-zinc-800">Parceria</label>
            <Dropdown inputId="indicador-parceria" value={form.parceriaId || null}
              options={parcerias.map((parceria) => ({ label: parceria.nome, value: parceria.id }))}
              onChange={(event) => setForm({ ...form, parceriaId: event.value ?? '', projetoId: '' })}
              placeholder="Selecione uma parceria" showClear filter />
          </div>
          <div className="flex flex-col gap-1">
            <label htmlFor="indicador-projeto" className="text-sm font-medium text-zinc-800">Projeto</label>
            <Dropdown inputId="indicador-projeto" value={form.projetoId || null}
              options={projetos.map((projeto) => ({ label: projeto.nome, value: projeto.id }))}
              onChange={(event) => setForm({ ...form, projetoId: event.value ?? '', parceriaId: '' })}
              placeholder="Selecione um projeto" showClear filter />
          </div>
          <div className="flex flex-col gap-1 md:col-span-2 xl:col-span-1">
            <label htmlFor="indicador-descricao" className="text-sm font-medium text-zinc-800">Descrição</label>
            <InputTextarea id="indicador-descricao" rows={2} value={form.descricao ?? ''}
              onChange={(event) => setForm({ ...form, descricao: event.target.value })} autoResize />
          </div>
          <div className="flex flex-wrap justify-end gap-2 md:col-span-2 xl:col-span-3">
            {editando && <Button type="button" label="Cancelar" text onClick={limparFormulario} />}
            <Button type="submit" icon={editando ? 'pi pi-check' : 'pi pi-plus'}
              label={editando ? 'Salvar alterações' : 'Cadastrar indicador'} loading={saving} />
          </div>
        </form>
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-4 shadow-sm">
        <div className="mb-3 flex flex-wrap items-center justify-between gap-2 px-1">
          <div>
            <h2 className="text-lg font-semibold text-zinc-900">Indicadores cadastrados</h2>
            <p className="text-sm text-zinc-500">Valores atualizados conforme as medições registradas.</p>
          </div>
          <Button type="button" icon="pi pi-refresh" label="Atualizar" text
            onClick={() => {
              setLoading(true)
              void carregar()
            }} />
        </div>
        <DataTable value={itens} loading={loading} dataKey="id" emptyMessage="Nenhum indicador cadastrado.">
          <Column field="nome" header="Indicador" />
          <Column field="descricao" header="Descrição" body={(item: Indicador) => item.descricao || '—'} />
          <Column header="Vínculo" body={(item: Indicador) => vinculo(item)} />
          <Column header="Valor atual" body={(item: Indicador) => item.valorApurado === null
            ? 'Sem medições'
            : `${numero.format(item.valorApurado)} ${item.unidade}`} />
          <Column header="Apuração" body={(item: Indicador) => OPERACAO_OPTIONS.find((option) => option.value === item.operacaoApuracao)?.label ?? item.operacaoApuracao} />
          <Column header="Ações" body={(item: Indicador) => (
            <div className="flex gap-1">
              <Button type="button" icon="pi pi-pencil" text rounded aria-label={`Editar ${item.nome}`} onClick={() => editar(item)} />
              <Button type="button" icon="pi pi-trash" text rounded severity="danger" aria-label={`Excluir ${item.nome}`} onClick={() => void excluir(item.id)} />
            </div>
          )} />
        </DataTable>
      </section>
    </div>
  )
}
