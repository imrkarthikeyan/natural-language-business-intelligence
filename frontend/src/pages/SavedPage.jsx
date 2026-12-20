import { useEffect,useState } from 'react'
import api from '../services/api'
import { Trash2 } from 'lucide-react'
export default function SavedPage(){
 const [items,setItems]=useState([]),[error,setError]=useState('')
 const load=()=>api.get('/dashboards').then(r=>setItems(r.data)).catch(e=>setError(e.response?.data?.message||'Unable to load dashboards'))
 useEffect(load,[])
 const remove=async id=>{await api.delete(`/dashboards/${id}`);load()}
 return <div className="page"><header className="page-header"><div><h1>Saved Dashboards</h1><p>Dashboards available for reuse.</p></div></header>{error&&<div className="error">{error}</div>}<div className="saved-grid">{items.map(i=><article key={i.id}><div className="saved-preview"/><h3>{i.title}</h3><p>{i.originalPrompt}</p><footer><span>{i.dashboardType}</span><button onClick={()=>remove(i.id)}><Trash2 size={16}/></button></footer></article>)}</div></div>
}
