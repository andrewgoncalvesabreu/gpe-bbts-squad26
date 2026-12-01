import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { StatCard } from '../../components/common/StatCard'
import { useToast } from '../../components/common/toastContext'
import { parceiroService } from '../../services/parceiroService'
import { dashboardService } from '../../services/dashboardService'
import type { Parceiro } from '../../types/parceiro'
import type { DashboardFiltros, DashboardIndicador, DashboardResumo } from '../../types/dashboard'
import { parseApiError } from '../../utils/apiError'

const EMPTY: DashboardResumo = {
  quantidadeParcerias: 0,
  parceriasPorStatus: {},
  totalInvestido: 0,
  beneficiosEsperados: [],
  indicadores: [],
}

const currency = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
const number = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 2 })

export default function DashboardPage() {
  const toast = useToast()
  const [resumo, setResumo] = useState(EMPTY)
  const [parceiros, setParceiros] = useState<Parceiro[]>([])
  const [parceiroId, setParceiroId] = useState<string | null>(null)
  const [inicio, setInicio] = useState('')
  const [fim, setFim] = useState('')
  const [areaDemandante, setAreaDemandante] = useState('')
  const [loading, setLoading] = useState(false)

  const consultar = useCallback(async (filtros: DashboardFiltros = {}) => {
    setLoading(true)
    try {
      const resultado = await dashboardService.consultar(filtros)
      setResumo(resultado)
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setLoading(false)
    }
  }, [toast])

  useEffect(() => {
    void Promise.all([
      parceiroService.listar(),
      dashboardService.consultar(),
    ]).then(([listaParceiros, dados]) => {
      setParceiros(listaParceiros)
      setResumo(dados)
    }).catch((error: unknown) => {
      toast.error(parseApiError(error).message)
    })
  }, [toast])

  const filtrar = (event: FormEvent) => {
    event.preventDefault()
    if (inicio && fim && fim < inicio) {
      toast.error('A data final não pode ser anterior à data inicial.')
      return
    }
    void consultar({
      parceiroId: parceiroId || undefined,
      inicio: inicio || undefined,
      fim: fim || undefined,
      areaDemandante: areaDemandante.trim() || undefined,
    })
  }

  const limpar = () => {
    setParceiroId(null)
    setInicio('')
    setFim('')
    setAreaDemandante('')
    void consultar()
  }

  const statusEntries = Object.entries(resumo.parceriasPorStatus)
  const maiorQuantidade = Math.max(1, ...statusEntries.map(([, quantidade]) => quantidade))

  return (
    <div className="flex flex-col gap-6">
      <header>
        <h1 className="text-2xl font-bold">Painel executivo</h1>
        <p className="mt-1 text-sm text-zinc-600">Visão consolidada das parcerias, investimentos, benefícios e indicadores.</p>
      </header>

      <form onSubmit={filtrar} className="grid gap-3 rounded-xl border border-zinc-200 bg-white p-4 md:grid-cols-2 lg:grid-cols-5">
        <Dropdown
          value={parceiroId}
          options={parceiros.map((parceiro) => ({ label: parceiro.razaoSocial, value: parceiro.id }))}
          onChange={(event) => setParceiroId(event.value)}
          placeholder="Todos os parceiros"
          showClear
          filter
        />
        <label className="flex flex-col gap-1 text-xs text-zinc-500">
          Início
          <InputText type="date" value={inicio} onChange={(event) => setInicio(event.target.value)} />
        </label>
        <label className="flex flex-col gap-1 text-xs text-zinc-500">
          Fim
          <InputText type="date" value={fim} onChange={(event) => setFim(event.target.value)} />
        </label>
        <InputText value={areaDemandante} onChange={(event) => setAreaDemandante(event.target.value)} placeholder="Área demandante" />
        <div className="flex items-center justify-end gap-2">
          <Button type="button" label="Limpar" text onClick={limpar} />
          <Button type="submit" icon="pi pi-filter" label="Aplicar" loading={loading} />
        </div>
      </form>

      <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3" aria-label="Indicadores gerais">
        <StatCard label="Parcerias" value={resumo.quantidadeParcerias} hint="Total conforme filtros selecionados" />
        <StatCard label="Investimentos executados" value={currency.format(resumo.totalInvestido)} hint="Lançamentos financeiros registrados" />
        <StatCard label="Benefícios identificados" value={resumo.beneficiosEsperados.length} hint="Benefícios esperados nas oportunidades" />
      </section>

      <section className="grid gap-5 lg:grid-cols-2">
        <div className="rounded-xl border border-zinc-200 bg-white p-5">
          <h2 className="mb-4 text-lg font-semibold">Parcerias por status</h2>
          {statusEntries.length === 0 ? (
            <p className="text-sm text-zinc-500">Nenhuma parceria encontrada.</p>
          ) : (
            <ul className="flex flex-col gap-3">
              {statusEntries.map(([status, quantidade]) => (
                <li key={status} className="grid grid-cols-[7rem_1fr_2rem] items-center gap-3 text-sm">
                  <span>{status.replaceAll('_', ' ')}</span>
                  <span className="h-3 overflow-hidden rounded-full bg-zinc-100">
                    <span className="block h-full rounded-full bg-sky-600" style={{ width: `${(quantidade / maiorQuantidade) * 100}%` }} />
                  </span>
                  <strong className="text-right">{quantidade}</strong>
                </li>
              ))}
            </ul>
          )}
        </div>

        <div className="rounded-xl border border-zinc-200 bg-white p-5">
          <h2 className="mb-4 text-lg font-semibold">Benefícios esperados</h2>
          {resumo.beneficiosEsperados.length === 0 ? (
            <p className="text-sm text-zinc-500">Nenhum benefício encontrado para os filtros selecionados.</p>
          ) : (
            <ul className="list-disc space-y-2 pl-5 text-sm text-zinc-700">
              {resumo.beneficiosEsperados.map((beneficio, index) => <li key={`${index}-${beneficio}`}>{beneficio}</li>)}
            </ul>
          )}
        </div>
      </section>

      <section className="rounded-xl border border-zinc-200 bg-white p-4">
        <h2 className="mb-3 text-lg font-semibold">Desempenho dos indicadores</h2>
        <DataTable value={resumo.indicadores} loading={loading} dataKey="id" emptyMessage="Nenhum indicador apurado.">
          <Column field="nome" header="Indicador" />
          <Column header="Atual" body={(item: DashboardIndicador) => item.valorAtual === null ? '—' : `${number.format(item.valorAtual)} ${item.unidade}`} />
          <Column header="Meta" body={(item: DashboardIndicador) => item.valorMeta === null ? '—' : `${number.format(item.valorMeta)} ${item.unidade}`} />
          <Column header="Atingimento" body={(item: DashboardIndicador) => item.percentualAtingimento === null ? '—' : `${number.format(item.percentualAtingimento)}%`} />
        </DataTable>
      </section>
    </div>
  )
}
