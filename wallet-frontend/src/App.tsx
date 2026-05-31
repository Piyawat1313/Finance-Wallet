import { useEffect, useState } from 'react'
import reactLogo from './assets/react.svg'
import viteLogo from './assets/vite.svg'
import heroImg from './assets/hero.png'
import './App.css'
import Dashboard from './component/Dashboard'
import Auth from './component/Auth'

function App() {

  const [isAuthenticated, setIsAuthenticated] = useState<boolean>(false);
  const [checkingAuth, setCheckingAuth] = useState<boolean>(true);

  // ฟังก์ชั่นเช็คสถานะล็อกอิน
  const checkToken = () => {
    const token = localStorage.getItem('token');
    
    if(token){
      setIsAuthenticated(true);
    } 
    else{
      setIsAuthenticated(false);
    }
    setCheckingAuth(false);
  };


  useEffect(() => {
    checkToken();
  }, []);


  // ฟังก์ชั่นออกจากระบบ
  const handleLogout = () => {
    localStorage.removeItem('token');
    setIsAuthenticated(false);
  };


  if(checkingAuth){
    return(
      <div className="min-h-screen flex items-center justify-center bg-slate-50">
        <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-emerald-600"></div>
      </div>
    );
  }




  return (
      <div>
        {isAuthenticated ? (
          <Dashboard/>
        ) : (
          <Auth onAuthSuccess={checkToken}/>
        )}
      </div>

  );
}

export default App
