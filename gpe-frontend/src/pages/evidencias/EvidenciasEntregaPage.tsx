import { useState, type FormEvent } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { InputText } from 'primereact/inputtext'
import { evidenciaEntregaService } from '../../services/evidenciaEntregaService'
import type { EvidenciaEntrega } from '../../types/monitoramento'
import { useToast } from '../../components/common/toastContext'
import { parseApiError } from '../../utils/apiError'
import { formatDateTime } from '../../utils/format'

const MAX_FILE_SIZE_BYTES = 20 * 1024 * 1024

export default function EvidenciasEntregaPage() {
  const toast = useToast()
  const [entregaId, setEntregaId] = useState('')
  const [arquivo, setArquivo] = useState<File | null>(null)
  const [itens, setItens] = useState<EvidenciaEntrega[]>([])
  const [carregada, setCarregada] = useState(false)
  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)

  async function carregar(id = entregaId) {
    const idLimpo = id.trim()
    if (!idLimpo) {
      toast.error('Informe o ID da entrega para consultar as evidências.')
      return
    }
    setLoading(true)
    try {
      setItens(await evidenciaEntregaService.listar(idLimpo))
      setEntregaId(idLimpo)
      setCarregada(true)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setLoading(false)
    }
  }

  function selecionarArquivo(file?: File) {
    if (!file) {
      setArquivo(null)
      return
    }
    if (file.size > MAX_FILE_SIZE_BYTES) {
      setArquivo(null)
      toast.error('O arquivo excede o limite de 20 MB.')
      return
    }
    setArquivo(file)
  }

  async function enviar(event: FormEvent) {
    event.preventDefault()
    if (!arquivo || !entregaId.trim()) return
    setSaving(true)
    try {
      await evidenciaEntregaService.enviar(entregaId.trim(), arquivo)
      toast.success('Evidência enviada com sucesso.')
      setArquivo(null)
      const input = document.getElementById('evidencia-arquivo') as HTMLInputElement | null
      if (input) input.value = ''
      await carregar(entregaId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  async function baixar(evidencia: EvidenciaEntrega) {
    try {
      const blob = await evidenciaEntregaService.baixar(evidencia.id)
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = evidencia.nomeOriginal
      link.click()
      URL.revokeObjectURL(url)
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }

  async function excluir(id: string) {
    try {
      await evidenciaEntregaService.excluir(id)
      toast.success('Evidência removida.')
      await carregar(entregaId)
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }

  return (
    <div className="mx-auto flex w-full max-w-6xl flex-col gap-6">
      <header>
        <p className="text-sm font-medium text-zinc-500">Projetos e execução</p>
        <h1 className="mt-1 text-2xl font-bold text-zinc-900">Evidências da entrega</h1>
        <p className="mt-1 text-sm text-zinc-600">Anexe e consulte documentos comprobatórios vinculados a uma entrega.</p>
      </header>

      <section className="rounded-xl border border-zinc-200 bg-white p-5 shadow-sm">
        <h2 className="text-lg font-semibold text-zinc-900">Localizar entrega</h2>
        <p className="mt-1 text-sm text-zinc-500">Informe o identificador da entrega do plano de trabalho.</p>
        <form onSubmit={(event) => { event.preventDefault(); void carregar() }} className="mt-4 flex flex-col gap-3 sm:flex-row sm:items-end">
          <div className="flex flex-1 flex-col gap-1">
            <label htmlFor="evidencia-entrega-id" className="text-sm font-medium text-zinc-800">ID da entrega <span className="text-red-600">*</span></label>
            <InputText
              id="evidencia-entrega-id"
              required
              value={entregaId}
              onChange={(event) => setEntregaId(event.target.value)}
              placeholder="Cole o UUID da entrega"
              className="w-full"
            />
          </div>
          <Button type="submit" icon="pi pi-search" label="Carregar evidências" loading={loading} />
        </form>
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-5 shadow-sm">
        <div className="mb-4">
          <h2 className="text-lg font-semibold text-zinc-900">Enviar evidência</h2>
          <p className="mt-1 text-sm text-zinc-500">PDF, DOCX, XLSX, PNG ou JPEG; tamanho máximo de 20 MB.</p>
        </div>
        <form onSubmit={enviar} className="flex flex-col gap-4 sm:flex-row sm:items-end">
          <div className="flex min-w-0 flex-1 flex-col gap-1">
            <label htmlFor="evidencia-arquivo" className="text-sm font-medium text-zinc-800">Arquivo <span className="text-red-600">*</span></label>
            <input
              id="evidencia-arquivo"
              required
              type="file"
              accept=".pdf,.docx,.xlsx,.png,.jpg,.jpeg"
              onChange={(event) => selecionarArquivo(event.target.files?.[0])}
              className="w-full rounded-md border border-zinc-300 bg-white text-sm text-zinc-700 file:mr-3 file:cursor-pointer file:border-0 file:bg-zinc-100 file:px-4 file:py-2.5 file:font-medium file:text-zinc-800 hover:file:bg-zinc-200"
            />
            {arquivo && <span className="text-xs text-zinc-500">{arquivo.name} · {(arquivo.size / (1024 * 1024)).toFixed(2)} MB</span>}
          </div>
          <Button type="submit" icon="pi pi-upload" label="Enviar evidência" loading={saving}
            disabled={!arquivo || !entregaId.trim()} />
        </form>
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-4 shadow-sm">
        <div className="mb-3 flex flex-wrap items-center justify-between gap-2 px-1">
          <div>
            <h2 className="text-lg font-semibold text-zinc-900">Arquivos anexados</h2>
            <p className="text-sm text-zinc-500">{carregada ? `Entrega ${entregaId}` : 'Carregue uma entrega para visualizar seus arquivos.'}</p>
          </div>
          {carregada && <span className="rounded-full bg-zinc-100 px-3 py-1 text-xs font-medium text-zinc-600">{itens.length} arquivos</span>}
        </div>
        <DataTable value={itens} loading={loading} dataKey="id" emptyMessage="Nenhuma evidência anexada a esta entrega.">
          <Column field="nomeOriginal" header="Arquivo" />
          <Column field="tipoConteudo" header="Formato" />
          <Column header="Tamanho" body={(item: EvidenciaEntrega) => `${(item.tamanhoBytes / 1024).toFixed(0)} KB`} />
          <Column header="Enviado em" body={(item: EvidenciaEntrega) => formatDateTime(item.dataCriacao)} />
          <Column header="Ações" body={(item: EvidenciaEntrega) => (
            <div className="flex gap-1">
              <Button type="button" icon="pi pi-download" text rounded aria-label={`Baixar ${item.nomeOriginal}`} onClick={() => void baixar(item)} />
              <Button type="button" icon="pi pi-trash" text rounded severity="danger" aria-label={`Excluir ${item.nomeOriginal}`} onClick={() => void excluir(item.id)} />
            </div>
          )} />
        </DataTable>
      </section>
    </div>
  )
}
