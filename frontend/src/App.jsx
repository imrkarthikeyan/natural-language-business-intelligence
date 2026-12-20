import { useEffect, useState } from 'react'
import { Navigate, Route, Routes, useLocation } from 'react-router-dom'
import LoginPage from './pages/LoginPage'
import BuilderPage from './pages/BuilderPage'
import HistoryPage from './pages/HistoryPage'
import SavedPage from './pages/SavedPage'
import SchemaPage from './pages/SchemaPage'
import Sidebar from './components/Sidebar'

export default function App(){
  const [token,setToken]=useState(()=>localStorage.getItem('dashboard_token'))
  const location=useLocation()
  useEffect(()=>{if(location.pathname!='/login'&&!token){}},[location,token])
  const login=(auth)=>{
    localStorage.setItem('dashboard_token',auth.token)
    localStorage.setItem('dashboard_user',JSON.stringify(auth))
    setToken(auth.token)
  }
  const logout=()=>{localStorage.removeItem('dashboard_token');localStorage.removeItem('dashboard_user');setToken(null)}
  if(!token)return <Routes><Route path="*" element={<LoginPage onLogin={login}/>}/></Routes>
  return <div className="app-shell"><Sidebar onLogout={logout}/><main className="content"><Routes>
    <Route path="/" element={<Navigate to="/create"/>}/>
    <Route path="/create" element={<BuilderPage/>}/>
    <Route path="/history" element={<HistoryPage/>}/>
    <Route path="/saved" element={<SavedPage/>}/>
    <Route path="/sources" element={<SchemaPage/>}/>
  </Routes></main></div>
}
