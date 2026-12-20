import { useEffect,useState } from 'react'
import api from '../services/api'
export default function SchemaPage(){
 const [tables,setTables]=useState([]),[selected,setSelected]=useState(null)
 useEffect(()=>{api.get('/schema/tables').then(r=>setTables(r.data))},[])
 const open=async name=>{const r=await api.get(`/schema/tables/${name}`);setSelected(r.data)}
 return <div className="page"><header className="page-header"><div><h1>Data Sources</h1><p>ClickHouse analytics tables.</p></div></header><div className="source-layout"><aside>{tables.map(t=><button key={t} onClick={()=>open(t)}>{t}</button>)}</aside>{selected&&<div className="table-wrap"><h2>{selected.table}</h2><table><thead><tr><th>Column</th><th>Type</th><th>Comment</th></tr></thead><tbody>{selected.columns.map(c=><tr key={c.name}><td>{c.name}</td><td>{c.type}</td><td>{c.comment||'-'}</td></tr>)}</tbody></table></div>}</div></div>
}
