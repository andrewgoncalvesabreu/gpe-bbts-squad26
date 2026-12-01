import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { Button } from 'primereact/button'
import { useToast } from '../../components/common/toastContext'
import { comiteService } from '../../services/comiteService'
import type {
  Comite,
  ComiteParceria,
  ComiteParticipante,
  ComitePendencia,
  ComiteReuniao,
  StatusPendencia,
} from '../../types/comite'
import { parseApiError } from '../../utils/apiError'

const cardClass = 'rounded-xl border border-zinc-200 bg-white p-5'
const fieldClass = 'w-full rounded-lg border border-zinc-300 px-3 py-2 text-sm'
const labelClass = 'flex flex-col gap-1 text-sm font-medium text-zinc-700'
const gridClass = 'grid gap-3 md:grid-cols-2'
const statusNames: Record<StatusPendencia, string> = {
  ABERTA: 'Aberta',
  EM_ANDAMENTO: 'Em andamento',
  CONCLUIDA: 'Concluída',
}

function dataHoraInput(value: string) {
  return value ? value.slice(0, 16) : ''
}

export default function ComitesPage() {
  const toast = useToast()
  const [parcerias, setParcerias] = useState<ComiteParceria[]>([])
  const [comites, setComites] = useState<Comite[]>([])
  const [participantes, setParticipantes] = useState<ComiteParticipante[]>([])
  const [reunioes, setReunioes] = useState<ComiteReuniao[]>([])
  const [pendencias, setPendencias] = useState<ComitePendencia[]>([])
  const [selectedComiteId, setSelectedComiteId] = useState('')
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  const [editingComiteId, setEditingComiteId] = useState('')
  const [comiteForm, setComiteForm] = useState({ parceriaId: '', nome: '', descricao: '' })
  const [editingParticipanteId, setEditingParticipanteId] = useState('')
  const [participanteForm, setParticipanteForm] = useState({ nome: '', cargo: '', email: '' })
  const [editingReuniaoId, setEditingReuniaoId] = useState('')
  const [reuniaoForm, setReuniaoForm] = useState({
    dataReuniao: '',
    participantesIds: [] as string[],
    pauta: '',
    ata: '',
    deliberacoes: '',
  })
  const [editingPendenciaId, setEditingPendenciaId] = useState('')
  const [pendenciaForm, setPendenciaForm] = useState({
    reuniaoId: '',
    descricao: '',
    responsavel: '',
    prazo: '',
    status: 'ABERTA' as StatusPendencia,
  })

  const carregar = useCallback(async () => {
    try {
      const [partnershipList, committeeList] = await Promise.all([
        comiteService.listarParcerias(),
        comiteService.listar(),
      ])
      setParcerias(partnershipList)
      setComites(committeeList)
      setSelectedComiteId((current) =>
        current && committeeList.some((item) => item.id === current)
          ? current
          : committeeList[0]?.id ?? '',
      )
      setComiteForm((current) => ({
        ...current,
        parceriaId: current.parceriaId || partnershipList[0]?.id || '',
      }))
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setLoading(false)
    }
  }, [toast])

  const carregarDetalhes = useCallback(async () => {
    if (!selectedComiteId) {
      setParticipantes([])
      setReunioes([])
      setPendencias([])
      return
    }
    try {
      const [participantList, meetingList, pendingList] = await Promise.all([
        comiteService.listarParticipantes(selectedComiteId),
        comiteService.listarReunioes(selectedComiteId),
        comiteService.listarPendencias(selectedComiteId),
      ])
      setParticipantes(participantList)
      setReunioes(meetingList)
      setPendencias(pendingList)
    } catch (error) {
      toast.error(parseApiError(error).message)
    }
  }, [selectedComiteId, toast])

  useEffect(() => {
    void carregar()
  }, [carregar])

  useEffect(() => {
    void carregarDetalhes()
  }, [carregarDetalhes])

  const executar = async (action: () => Promise<unknown>, message: string) => {
    setSaving(true)
    try {
      await action()
      toast.success(message)
      await Promise.all([carregar(), carregarDetalhes()])
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  const salvarComite = async (event: FormEvent) => {
    event.preventDefault()
    if (!comiteForm.parceriaId || !comiteForm.nome.trim() || !comiteForm.descricao.trim()) {
      toast.error('Informe a parceria, o nome e a descrição do comitê.')
      return
    }
    setSaving(true)
    try {
      const payload = {
        parceriaId: comiteForm.parceriaId,
        nome: comiteForm.nome.trim(),
        descricao: comiteForm.descricao.trim(),
      }
      const saved = editingComiteId
        ? await comiteService.atualizar(editingComiteId, payload)
        : await comiteService.criar(payload)
      setEditingComiteId('')
      setSelectedComiteId(saved.id)
      setComiteForm({ ...payload, nome: '', descricao: '' })
      toast.success(editingComiteId ? 'Comitê atualizado.' : 'Comitê cadastrado.')
      await carregar()
    } catch (error) {
      toast.error(parseApiError(error).message)
    } finally {
      setSaving(false)
    }
  }

  const editarComite = (comite: Comite) => {
    setSelectedComiteId(comite.id)
    setEditingComiteId(comite.id)
    setComiteForm({
      parceriaId: comite.parceriaId,
      nome: comite.nome,
      descricao: comite.descricao,
    })
  }

  const salvarParticipante = async (event: FormEvent) => {
    event.preventDefault()
    if (!selectedComiteId || !participanteForm.nome.trim() || !participanteForm.cargo.trim()) {
      toast.error('Informe o nome e o cargo/função do participante.')
      return
    }
    await executar(
      () => editingParticipanteId
        ? comiteService.atualizarParticipante(selectedComiteId, editingParticipanteId, participanteForm)
        : comiteService.criarParticipante(selectedComiteId, participanteForm),
      editingParticipanteId ? 'Participante atualizado.' : 'Participante cadastrado.',
    )
    setEditingParticipanteId('')
    setParticipanteForm({ nome: '', cargo: '', email: '' })
  }

  const salvarReuniao = async (event: FormEvent) => {
    event.preventDefault()
    if (!selectedComiteId || !reuniaoForm.dataReuniao || reuniaoForm.participantesIds.length === 0
      || !reuniaoForm.pauta.trim() || !reuniaoForm.ata.trim() || !reuniaoForm.deliberacoes.trim()) {
      toast.error('Preencha data, ao menos um participante, pauta, ata e deliberações.')
      return
    }
    await executar(
      () => editingReuniaoId
        ? comiteService.atualizarReuniao(selectedComiteId, editingReuniaoId, reuniaoForm)
        : comiteService.criarReuniao(selectedComiteId, reuniaoForm),
      editingReuniaoId ? 'Reunião atualizada.' : 'Reunião cadastrada.',
    )
    setEditingReuniaoId('')
    setReuniaoForm({ dataReuniao: '', participantesIds: [], pauta: '', ata: '', deliberacoes: '' })
  }

  const salvarPendencia = async (event: FormEvent) => {
    event.preventDefault()
    if (!selectedComiteId || !pendenciaForm.reuniaoId || !pendenciaForm.descricao.trim()
      || !pendenciaForm.responsavel.trim() || !pendenciaForm.prazo) {
      toast.error('Informe reunião, descrição, responsável e prazo da pendência.')
      return
    }
    const payload = {
      descricao: pendenciaForm.descricao.trim(),
      responsavel: pendenciaForm.responsavel.trim(),
      prazo: pendenciaForm.prazo,
      status: pendenciaForm.status,
    }
    await executar(
      () => editingPendenciaId
        ? comiteService.atualizarPendencia(editingPendenciaId, payload)
        : comiteService.criarPendencia(selectedComiteId, pendenciaForm.reuniaoId, payload),
      editingPendenciaId ? 'Pendência atualizada.' : 'Pendência cadastrada.',
    )
    setEditingPendenciaId('')
    setPendenciaForm({ reuniaoId: '', descricao: '', responsavel: '', prazo: '', status: 'ABERTA' })
  }

  const editarReuniao = (reuniao: ComiteReuniao) => {
    setEditingReuniaoId(reuniao.id)
    setReuniaoForm({
      dataReuniao: dataHoraInput(reuniao.dataReuniao),
      participantesIds: reuniao.participantes.map((item) => item.id),
      pauta: reuniao.pauta,
      ata: reuniao.ata,
      deliberacoes: reuniao.deliberacoes,
    })
  }

  const editarPendencia = (pendencia: ComitePendencia) => {
    setEditingPendenciaId(pendencia.id)
    setPendenciaForm({
      reuniaoId: pendencia.reuniaoId,
      descricao: pendencia.descricao,
      responsavel: pendencia.responsavel,
      prazo: pendencia.prazo,
      status: pendencia.status,
    })
  }

  const cancelarEdicao = (section: 'comite' | 'participante' | 'reuniao' | 'pendencia') => {
    if (section === 'comite') {
      setEditingComiteId('')
      setComiteForm({ parceriaId: parcerias[0]?.id ?? '', nome: '', descricao: '' })
    } else if (section === 'participante') {
      setEditingParticipanteId('')
      setParticipanteForm({ nome: '', cargo: '', email: '' })
    } else if (section === 'reuniao') {
      setEditingReuniaoId('')
      setReuniaoForm({ dataReuniao: '', participantesIds: [], pauta: '', ata: '', deliberacoes: '' })
    } else {
      setEditingPendenciaId('')
      setPendenciaForm({ reuniaoId: '', descricao: '', responsavel: '', prazo: '', status: 'ABERTA' })
    }
  }

  const alternarParticipante = (id: string) => {
    setReuniaoForm((form) => ({
      ...form,
      participantesIds: form.participantesIds.includes(id)
        ? form.participantesIds.filter((item) => item !== id)
        : [...form.participantesIds, id],
    }))
  }

  const dataFormatada = (value: string) => new Date(value).toLocaleString('pt-BR')

  return (
    <div className="flex flex-col gap-5">
      <header>
        <h1 className="text-2xl font-semibold text-zinc-900">Comitês e reuniões</h1>
        <p className="mt-1 text-sm text-zinc-600">
          Gerencie comitês vinculados a parcerias, participantes, reuniões e pendências.
        </p>
      </header>

      <div className="grid gap-5 xl:grid-cols-[minmax(0,1fr)_minmax(0,1.3fr)]">
        <section className={cardClass}>
          <h2 className="mb-4 text-lg font-semibold">{editingComiteId ? 'Editar comitê' : 'Cadastrar comitê'}</h2>
          <form onSubmit={salvarComite} className="flex flex-col gap-3">
            <label className={labelClass}>
              Parceria
              <select
                className={fieldClass}
                value={comiteForm.parceriaId}
                onChange={(event) => setComiteForm({ ...comiteForm, parceriaId: event.target.value })}
                required
              >
                <option value="">Selecione uma parceria</option>
                {parcerias.map((parceria) => (
                  <option key={parceria.id} value={parceria.id}>{parceria.nome}</option>
                ))}
              </select>
            </label>
            <label className={labelClass}>
              Nome
              <input className={fieldClass} maxLength={200} value={comiteForm.nome} required
                onChange={(event) => setComiteForm({ ...comiteForm, nome: event.target.value })} />
            </label>
            <label className={labelClass}>
              Descrição
              <textarea className={fieldClass} maxLength={2000} rows={3} value={comiteForm.descricao} required
                onChange={(event) => setComiteForm({ ...comiteForm, descricao: event.target.value })} />
            </label>
            <div className="flex gap-2">
              <Button type="submit" label={editingComiteId ? 'Salvar alterações' : 'Cadastrar comitê'}
                icon="pi pi-save" disabled={saving || !parcerias.length} />
              {editingComiteId && <Button type="button" label="Cancelar" severity="secondary" outlined
                onClick={() => cancelarEdicao('comite')} />}
            </div>
            {!parcerias.length && <p className="text-sm text-amber-700">Cadastre uma parceria antes de criar um comitê.</p>}
          </form>
        </section>

        <section className={cardClass}>
          <h2 className="mb-4 text-lg font-semibold">Comitês cadastrados</h2>
          {loading ? <p>Carregando…</p> : comites.length === 0 ? (
            <p className="text-sm text-zinc-500">Nenhum comitê cadastrado.</p>
          ) : (
            <div className="flex flex-col gap-2">
              {comites.map((comite) => (
                <article key={comite.id} className={`rounded-lg border p-3 ${selectedComiteId === comite.id ? 'border-blue-500 bg-blue-50' : 'border-zinc-200'}`}>
                  <button type="button" className="w-full text-left" onClick={() => setSelectedComiteId(comite.id)}>
                    <span className="font-semibold text-zinc-900">{comite.nome}</span>
                    <span className="block text-xs text-zinc-500">Parceria: {comite.parceriaNome}</span>
                    <span className="block text-sm text-zinc-600">{comite.descricao}</span>
                  </button>
                  <div className="mt-2 flex gap-2">
                    <Button type="button" label="Editar" icon="pi pi-pencil" size="small" outlined
                      onClick={() => editarComite(comite)} />
                    <Button type="button" label="Excluir" icon="pi pi-trash" size="small" severity="danger" outlined
                      onClick={() => {
                        if (window.confirm(`Excluir o comitê “${comite.nome}”?`)) {
                          void executar(() => comiteService.excluir(comite.id), 'Comitê excluído.')
                        }
                      }} />
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>
      </div>

      {selectedComiteId && (
        <>
          <div className="grid gap-5 xl:grid-cols-2">
            <section className={cardClass}>
              <h2 className="mb-4 text-lg font-semibold">Participantes</h2>
              <form onSubmit={salvarParticipante} className={`${gridClass} mb-4`}>
                <label className={labelClass}>Nome
                  <input className={fieldClass} maxLength={200} value={participanteForm.nome} required
                    onChange={(event) => setParticipanteForm({ ...participanteForm, nome: event.target.value })} />
                </label>
                <label className={labelClass}>Cargo ou função
                  <input className={fieldClass} maxLength={150} value={participanteForm.cargo} required
                    onChange={(event) => setParticipanteForm({ ...participanteForm, cargo: event.target.value })} />
                </label>
                <label className={labelClass}>E-mail (opcional)
                  <input className={fieldClass} type="email" maxLength={254} value={participanteForm.email}
                    onChange={(event) => setParticipanteForm({ ...participanteForm, email: event.target.value })} />
                </label>
                <div className="flex items-end gap-2">
                  <Button type="submit" label={editingParticipanteId ? 'Salvar' : 'Adicionar participante'}
                    icon="pi pi-user-plus" disabled={saving} />
                  {editingParticipanteId && <Button type="button" label="Cancelar" severity="secondary" outlined
                    onClick={() => cancelarEdicao('participante')} />}
                </div>
              </form>
              {participantes.length === 0 ? <p className="text-sm text-zinc-500">Nenhum participante cadastrado.</p> : (
                <ul className="divide-y divide-zinc-200">
                  {participantes.map((participante) => (
                    <li key={participante.id} className="flex flex-wrap items-center justify-between gap-2 py-2">
                      <span className="text-sm">
                        <strong>{participante.nome}</strong> · {participante.cargo}
                        {participante.email && <span className="block text-xs text-zinc-500">{participante.email}</span>}
                      </span>
                      <span className="flex gap-2">
                        <Button type="button" label="Editar" size="small" outlined onClick={() => {
                          setEditingParticipanteId(participante.id)
                          setParticipanteForm({
                            nome: participante.nome, cargo: participante.cargo, email: participante.email ?? '',
                          })
                        }} />
                        <Button type="button" label="Excluir" size="small" severity="danger" outlined
                          onClick={() => {
                            if (window.confirm(`Excluir ${participante.nome}?`)) {
                              void executar(
                                () => comiteService.excluirParticipante(selectedComiteId, participante.id),
                                'Participante excluído.',
                              )
                            }
                          }} />
                      </span>
                    </li>
                  ))}
                </ul>
              )}
            </section>

            <section className={cardClass}>
              <h2 className="mb-4 text-lg font-semibold">{editingReuniaoId ? 'Editar reunião' : 'Reuniões'}</h2>
              <form onSubmit={salvarReuniao} className="flex flex-col gap-3">
                <label className={labelClass}>Data e hora
                  <input className={fieldClass} type="datetime-local" value={reuniaoForm.dataReuniao} required
                    onChange={(event) => setReuniaoForm({ ...reuniaoForm, dataReuniao: event.target.value })} />
                </label>
                <fieldset className="rounded-lg border border-zinc-200 p-3">
                  <legend className="px-1 text-sm font-medium">Participantes da reunião</legend>
                  {participantes.length === 0 ? <p className="text-sm text-zinc-500">Cadastre participantes primeiro.</p> : (
                    <div className="grid gap-2 sm:grid-cols-2">
                      {participantes.map((participante) => (
                        <label key={participante.id} className="flex items-center gap-2 text-sm">
                          <input type="checkbox" checked={reuniaoForm.participantesIds.includes(participante.id)}
                            onChange={() => alternarParticipante(participante.id)} />
                          {participante.nome}
                        </label>
                      ))}
                    </div>
                  )}
                </fieldset>
                <label className={labelClass}>Pauta
                  <textarea className={fieldClass} rows={2} value={reuniaoForm.pauta} required
                    onChange={(event) => setReuniaoForm({ ...reuniaoForm, pauta: event.target.value })} />
                </label>
                <label className={labelClass}>Ata
                  <textarea className={fieldClass} rows={2} value={reuniaoForm.ata} required
                    onChange={(event) => setReuniaoForm({ ...reuniaoForm, ata: event.target.value })} />
                </label>
                <label className={labelClass}>Deliberações
                  <textarea className={fieldClass} rows={2} value={reuniaoForm.deliberacoes} required
                    onChange={(event) => setReuniaoForm({ ...reuniaoForm, deliberacoes: event.target.value })} />
                </label>
                <div className="flex gap-2">
                  <Button type="submit" label={editingReuniaoId ? 'Salvar reunião' : 'Cadastrar reunião'}
                    icon="pi pi-calendar-plus" disabled={saving || !participantes.length} />
                  {editingReuniaoId && <Button type="button" label="Cancelar" severity="secondary" outlined
                    onClick={() => cancelarEdicao('reuniao')} />}
                </div>
              </form>
              <div className="mt-5 flex flex-col gap-3">
                {reunioes.length === 0 ? <p className="text-sm text-zinc-500">Nenhuma reunião cadastrada.</p> : reunioes.map((reuniao) => (
                  <article key={reuniao.id} className="rounded-lg border border-zinc-200 p-3">
                    <div className="flex flex-wrap items-start justify-between gap-2">
                      <div>
                        <h3 className="font-semibold">{dataFormatada(reuniao.dataReuniao)}</h3>
                        <p className="text-xs text-zinc-500">
                          Participantes: {reuniao.participantes.map((item) => item.nome).join(', ')}
                        </p>
                      </div>
                      <div className="flex gap-2">
                        <Button type="button" label="Editar" size="small" outlined onClick={() => editarReuniao(reuniao)} />
                        <Button type="button" label="Excluir" size="small" severity="danger" outlined onClick={() => {
                          if (window.confirm('Excluir esta reunião?')) {
                            void executar(
                              () => comiteService.excluirReuniao(selectedComiteId, reuniao.id),
                              'Reunião excluída.',
                            )
                          }
                        }} />
                      </div>
                    </div>
                    <p className="mt-2 text-sm"><strong>Pauta:</strong> {reuniao.pauta}</p>
                    <p className="mt-1 text-sm"><strong>Ata:</strong> {reuniao.ata}</p>
                    <p className="mt-1 text-sm"><strong>Deliberações:</strong> {reuniao.deliberacoes}</p>
                  </article>
                ))}
              </div>
            </section>
          </div>

          <section className={cardClass}>
            <h2 className="mb-4 text-lg font-semibold">{editingPendenciaId ? 'Editar pendência' : 'Pendências'}</h2>
            <form onSubmit={salvarPendencia} className={`${gridClass} mb-5`}>
              <label className={labelClass}>Reunião de origem
                <select className={fieldClass} value={pendenciaForm.reuniaoId} required
                  onChange={(event) => setPendenciaForm({ ...pendenciaForm, reuniaoId: event.target.value })}>
                  <option value="">Selecione uma reunião</option>
                  {reunioes.map((reuniao) => (
                    <option key={reuniao.id} value={reuniao.id}>
                      {dataFormatada(reuniao.dataReuniao)} — {reuniao.pauta.slice(0, 70)}
                    </option>
                  ))}
                </select>
              </label>
              <label className={labelClass}>Descrição
                <input className={fieldClass} maxLength={2000} value={pendenciaForm.descricao} required
                  onChange={(event) => setPendenciaForm({ ...pendenciaForm, descricao: event.target.value })} />
              </label>
              <label className={labelClass}>Responsável
                <input className={fieldClass} maxLength={200} value={pendenciaForm.responsavel} required
                  onChange={(event) => setPendenciaForm({ ...pendenciaForm, responsavel: event.target.value })} />
              </label>
              <label className={labelClass}>Prazo
                <input className={fieldClass} type="date" value={pendenciaForm.prazo} required
                  onChange={(event) => setPendenciaForm({ ...pendenciaForm, prazo: event.target.value })} />
              </label>
              <label className={labelClass}>Status
                <select className={fieldClass} value={pendenciaForm.status}
                  onChange={(event) => setPendenciaForm({ ...pendenciaForm, status: event.target.value as StatusPendencia })}>
                  {Object.entries(statusNames).map(([value, name]) => <option key={value} value={value}>{name}</option>)}
                </select>
              </label>
              <div className="flex items-end gap-2">
                <Button type="submit" label={editingPendenciaId ? 'Salvar pendência' : 'Adicionar pendência'}
                  icon="pi pi-check-square" disabled={saving || !reunioes.length} />
                {editingPendenciaId && <Button type="button" label="Cancelar" severity="secondary" outlined
                  onClick={() => cancelarEdicao('pendencia')} />}
              </div>
            </form>
            {pendencias.length === 0 ? <p className="text-sm text-zinc-500">Nenhuma pendência registrada.</p> : (
              <div className="overflow-x-auto">
                <table className="w-full min-w-[680px] border-collapse text-left text-sm">
                  <thead><tr className="border-b border-zinc-200 text-zinc-600">
                    <th className="p-2">Descrição</th><th className="p-2">Responsável</th>
                    <th className="p-2">Prazo</th><th className="p-2">Status</th><th className="p-2">Ações</th>
                  </tr></thead>
                  <tbody>
                    {pendencias.map((pendencia) => (
                      <tr key={pendencia.id} className="border-b border-zinc-100">
                        <td className="p-2">{pendencia.descricao}</td>
                        <td className="p-2">{pendencia.responsavel}</td>
                        <td className="p-2">{new Date(`${pendencia.prazo}T00:00:00`).toLocaleDateString('pt-BR')}</td>
                        <td className="p-2">
                          <select className="rounded border border-zinc-300 px-2 py-1" value={pendencia.status}
                            aria-label={`Status da pendência: ${pendencia.descricao}`}
                            onChange={(event) => void executar(
                              () => comiteService.atualizarStatusPendencia(pendencia.id, event.target.value as StatusPendencia),
                              'Status atualizado.',
                            )}>
                            {Object.entries(statusNames).map(([value, name]) => <option key={value} value={value}>{name}</option>)}
                          </select>
                        </td>
                        <td className="p-2">
                          <span className="flex gap-2">
                            <Button type="button" label="Editar" size="small" outlined onClick={() => editarPendencia(pendencia)} />
                            <Button type="button" label="Excluir" size="small" severity="danger" outlined onClick={() => {
                              if (window.confirm('Excluir esta pendência?')) {
                                void executar(() => comiteService.excluirPendencia(pendencia.id), 'Pendência excluída.')
                              }
                            }} />
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </>
      )}
    </div>
  )
}
