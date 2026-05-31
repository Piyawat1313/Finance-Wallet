import { useState } from "react";
import { authApi } from "../api/authApi";
import { Wallet, Lock, User, Mail, ArrowRight } from "lucide-react";



interface AuthProps {
    onAuthSuccess: () => void; 
}

export default function Auth({ onAuthSuccess }: AuthProps){
    const [isLoginMode, setIsLoginMode] = useState<boolean>(false);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [error, setError] = useState<String | null>(null);

    // Form State
    const [username, setUsername] = useState<string>('');
    const [email, setEmail ] = useState<string>('');
    const [password, setPassword ] = useState<string>('');

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setError(null);
        setIsLoading(true);

        // ตรวจสอบข้อมูลหน้าบ้านก่อนส่งข้อมูลไปหลังบ้าน
        if(!username || !password || (!isLoginMode && !email)){
            setError('กรุณากรอกข้อมูลให้ครบ');
            setIsLoading(false);
            return;
        }

        try {
            if(isLoginMode){
                // login
                const data = await authApi.login(username, password);
                
                //save JWT Token in LocalStorage
                localStorage.setItem('token', data.token);
                alert('เข้าสู่ระบบสำเร็จ');
                onAuthSuccess();
            }
            else{
                // ให้ไป Register ก่อน
                await authApi.register(username, email, password);
                alert('สมัครสมาชิกสำเร็จ กรุณเข้าสู่ระบบ');
                setIsLoginMode(true);
                setPassword('');
            }
        } catch (err: any) {
            setError(err.response?.data?.message || 'เกิดข้อผิดพลาดจากระบบหลังบ้าน');
        }finally{
            setIsLoading(false);
        }
    };


    return (
        <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4 font-sans">
            <div className="bg-white w-full max-w-md rounded-2xl border border-slate-200 shadow-xl overflow-hidden">

                {/* ส่วนหัวการ์ด  */}
                <div className="bg-slate-900 text-white p-6 text-center relative">
                    <div className="bg-emerald-600 text-white p-2.5 rounded-xl w-fit mx-auto mb-3 shadow-lg shadow-emerald-600/30">
                        <Wallet size={24}/>
                    </div>
                    <h2 className="text-xl font-bold">FinanceWallet</h2>
                    <p className="text-xs text-slate-400 mt-1">
                        {isLoginMode ? 'เข้าสู่ระบบเพื่อจัดการกระเป๋าเงินของคุณ' : 'สมัครสมาชิกใหม่เพื่อเริ่มต้นใช้งาน'}
                    </p>
                </div>

                {/* ฟอร์มกรอกข้อมูล */}
                <form onSubmit={handleSubmit} className="p-6 flex flex-col gap-4">
                    {error && (
                        <div className="bg-rose-50 border border-rose-200 text-rose-600 text-xs p-3 rounded-xl font-medium">
                            {error}
                        </div>
                    )}

                    {/* ช่องกรอกข้อมูล Username */}
                    <div>
                        <label className="block text-xs font-medium text-slate-500 mb-1">ชื่อผู้ใช้งาน</label>
                        <div className="relative">
                            <span className="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400"><User size={16}/></span>
                            <input 
                                type="text"
                                value={username}
                                onChange={(e) => setUsername(e.target.value)}
                                placeholder="username"
                                className="w-full pl-10 pr-3.5 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-600 transition-all text-sm"
                                disabled={isLoading}
                                />
                        </div>
                    </div>

                    {/* ช่องกรอก Email แสดงเฉพาะตอนสมัครสมาชิก*/}
                    {!isLoginMode && (
                        <div className="animate-fadeIn">
                            <label className="block text-xs font-medium text-slate-500 mb-1">อีเมล</label>
                            <div className="relative">
                                <span className="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400"><Mail size={16}/></span>
                                <input type="email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                placeholder="email"
                                className="w-full pl-10 pr-3.5 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-600 transition-all text-sm"
                                disabled={isLoading}/>
                            </div>
                        </div>
                    )}


                    {/* ช่องกรอก Password */}
                    <div>
                        <label className="block text-xs font-medium text-slate-500 mb-1">รหัสผ่าน</label>
                        <div className="relative">
                            <span className="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400"><Lock size={16}/></span>
                            <input 
                                type="password" 
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                placeholder="password"
                                className="w-full pl-10 pr-3.5 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-600 transition-all text-sm"
                                disabled={isLoading}/>
                        </div>
                    </div>

                    {/* ปุ่ม Submit */}
                    <button
                        type="submit"
                        disabled={isLoading}
                        className="w-full bg-emerald-600 hover:bg-emerald-700 disabled:bg-slate-200 text-white font-medium py-2.5 rounded-xl transition-all flex items-center justify-center gap-1.5 text-sm mt-2 shadow-md shadow-emerald-600/10"
                        >
                            {isLoading ? 'กำลังประมวลผล' :  isLoginMode ? 'เข้าสู่ระบบ' : 'สมัครสมาชิก'}
                            {!isLoading && <ArrowRight size={16}/>}
                    </button>

                    {/* ส่วนสลับโหมดล็อกอิน กับ สมัครสมาชิก */}
                    <div className="text-center mt-2">
                        <button
                            type="button"
                            onClick={() => {
                                setIsLoginMode(!isLoginMode);
                                setError(null);
                            }}
                            className="text-xs text-emerald-600 hover:text-emerald-700 font-medium transition-all"
                            >
                                {isLoginMode ? 'ยังไม่มีบัญชี ? สมัครสมาชิกที่นี่' : 'มีบัญชีอยู่แล้ว ? โปรดเข้าสู่ระบบ'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}