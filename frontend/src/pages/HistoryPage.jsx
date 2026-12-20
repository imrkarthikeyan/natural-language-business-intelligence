import { useEffect,useState } from 'react'
import api from '../services/api'
import { useNavigate } from 'react-router-dom'
export default function HistoryPage(){
 const [items,setItems]=useState([]),[error,setError]=useState('')
 useEffect(()=>{api.get('/nlp-dashboard/get-recent-prompts').then(r=>setItems(r.data)).catch(e=>setError(e.response?.data?.message||'Unable to load history'))},[])
 const navigate=useNavigate()
 return <div className="page"><header className="page-header"><div><h1>Recent Prompts</h1><p>Your latest dashboard requests.</p></div></header>{error&&<div className="error">{error}</div>}<div className="history-list">{items.map(i=><button key={i.id} onClick={()=>navigate('/create')}><div><strong>{i.prompt}</strong><small>{new Date(i.createTime).toLocaleString()} · {i.dashboardType}</small></div><span className={i.isSatisfied===true?'good':i.isSatisfied===false?'bad':''}>{i.isSatisfied==null?'No feedback':i.isSatisfied?'Satisfied':'Needs work'}</span></button>)}</div></div>
}
