import { BarChart3, Database, History, LayoutDashboard, LogOut, Plus, Settings } from 'lucide-react'
import { NavLink } from 'react-router-dom'

export default function Sidebar({onLogout}){
  const items=[['Overview','/create',LayoutDashboard],['Create Dashboard','/create',Plus],['Recent Prompts','/history',History],['Saved Dashboards','/saved',BarChart3],['Data Sources','/sources',Database],['Settings','/settings',Settings]]
  return <aside className="sidebar"><div className="brand"><div className="brand-mark"><BarChart3 size={20}/></div><span>DashAI</span></div><nav>{items.map(([label,path,Icon])=><NavLink key={label+path} to={path} className={({isActive})=>isActive?'nav-item active':'nav-item'}><Icon size={18}/><span>{label}</span></NavLink>)}</nav><button className="logout" onClick={onLogout}><LogOut size={17}/>Sign out</button></aside>
}
