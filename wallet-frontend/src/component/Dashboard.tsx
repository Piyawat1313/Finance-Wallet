import Deposit from "./Deposit";
import { useEffect, useState } from "react";
import { type Wallet, type Transaction } from "../types";
import { walletApi } from "../api/walletApi";
import { ArrowUpRight, ArrowDownLeft, Wallet as WalletIcon, ArrowRight, RefreshCw } from 'lucide-react';


export default function Dashboard(){
    const [wallet, setWallet] = useState<Wallet | null>(null);
    const [transactions, setTransactions] = useState<Transaction[]>([]);
    const [isLoading, setIsLoading] = useState<boolean>(true);
    const [ error, setError] = useState<string | null>(null);


    // From state
    const [toWalletId, setTowalletId] = useState<string>('');
    const [amount, setAmount] = useState<string>('');
    const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
    const [isDepositOpen, setIsDepositOpen] = useState<boolean>(false);
    
    // function load data
    const fetchData = async () => {
        try {
            setIsLoading(true);
            setError(null);

            const [walletData, txData] = await Promise.all([
                walletApi.getProfileWallet(),
                walletApi.getTransactionHistory(0, 10)
            ]);

            setWallet(walletData);
            setTransactions(txData.content);
        } catch (err: any) {
            setError(err.response?.data?.message || 'เกิดข้อผิดพลาดในการโหลดข้อมูล');
        }finally{
            setIsLoading(false);
        }
    };

    useEffect(() => {
        fetchData();
    }, []);

    // ฟังก์ชั่นจัดการเรื่องโอนเงิน
    const handleTransfer = async (e: React.FormEvent) => {
        e.preventDefault();
        const targetId = Number(toWalletId);
        const transferAmount = Number(amount);

        // ตรวจสอบข้อมูลหน้าบ้านก่อนยิง API
        if(!targetId || !transferAmount){
            alert('กรุณากรอกข้อมูลให้ครบถ้วน');
            return;
        }

        if(transferAmount <= 0){
            alert('จำนวนเงินต้องมากกว่า 0 บาท');
            return;
        }

        if(wallet && wallet.balance < transferAmount){
            alert('ยอดเงินในบัญชีของคุณไม่เพียงพอ');
            return;
        }

        if(wallet && wallet.id === targetId){
            alert('ไม่สามารถโอนเงินให้กระเป๋าตังตัวเองได้');
            return;
        }

        try {
            setIsSubmitting(true);

            // ยิง API โอนเงินไปยังหลังบ้าน
            await walletApi.transferMoney({ toWalletId: targetId, amount: transferAmount});

            // แจ้งเตือนและรีเฟรชข้อมูลใหม่หลังจากโอนเงินสำเร็จ
            alert('โอนเงินสำเร็จ');
            setTowalletId('');
            setAmount('');
            fetchData();

        } catch (err: any) {
            alert(err.response?.data?.message || 'การโอนเงินล้มเหลว');            
        }finally{
            setIsSubmitting(false);
        }
    };

    if(isLoading && !wallet){
        return (
            <div className="min-h-screen flex items-center justify-center bg-slate-50">
                <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-emerald-600"></div>
            </div>
        );
    }

    return(
        <div className="min-h-screen bg-slate-50 text-slate-800 font-sans">
            
            {/* Navbar */}
            <nav className="bg-white border-b border-slate-200 px-6 py-4 flex justify-between items-center sticky top-0 z-10">
                <div className="flex items-center gap-2 font-bold text-xl text-slate-900">
                    <div className="bg-emerald-600 text-white p-2 rounded-lg">
                    <WalletIcon size={20}/>
                </div>

                <span>Finance <span className="text-emerald-600">Wallet</span></span>
                </div>
                <button
                    onClick={() => {
                        localStorage.removeItem('token');
                        window.location.reload();
                    }}
                    className="text-sm bg-slate-100 hover:bg-slate-200 text-slate-700 px-4 py-2 rounded-lg transition-all">
                    ออกจากระบบ
                </button>
            </nav>

            {/* Main Container */}
            <main className="max-w-6xl mx-auto p-6 grid grid-cols-1 md:grid-cols-3 gap-6">

                {/* คอลั่มซ้าย ยอดเงิน + ฟอร์มโอนเงิน */}
                <div className="md:col-span-1 flex flex-col gap-6">

                    {/* การ์ดยอดเงิน */}
                    <div className="bg-gradient-to-br from-slate-900 via-slate-950 to-blue-950 text-white p-6 rounded-2xl shadow-xl relative overflow-hidden group">
                        <p className="text-slate-400 text-xs font-medium tracking-wider uppercase">ยอดเงินคงเหลือ (Wallet ID: {wallet?.id})</p>
                        <h2 className="text-3xl font-bold mt-2 tracking-tight">
                           ฿{wallet?.balance.toLocaleString('th-TH', {minimumFractionDigits: 2}) || '0.00'} 
                        </h2>

                        {/* ปุ่มฝากเงิน */}
                        <div className="mt-4">
                            <button
                                onClick={() => setIsDepositOpen(true)}
                                className="bg-white/10 hover:bg-white/20  text-white text-xs font-semibold px-4 py-2 rounded-xl transition-all backdrop-blur-sm border border-white/10 flex items-center gap-1"
                                >
                                    ➕ ฝากเงินเข้าระบบ
                            </button>
                        </div>
                        
                        <div className="mt-4 flex justify-between items-end">
                            <p className="text-xs text-slate-500 font-mono">CURRENCY: {wallet?.currency || 'TH'}</p>
                            <span className="bg-emerald-500/20 text-emerald-400 text-xs px-2.5 py-1 rounded-md border border-emerald-500/30 font-medium">
                                ใช้งานได้ปกติ
                            </span>
                        </div>
                    </div>

                    {/* ฟอร์มโอนเงิน */}
                    <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                        <h3 className="text-base font-semibold text-slate-900 mb-4">โอนเงิน</h3>
                        <form onSubmit={handleTransfer} className="flex flex-col gap-4">
                            <div>
                                <label className=" block text-xs font-medium text-slate-500 mb-1">กระเป๋าเงินผู้รับ(Wallet Id)</label>
                                <input type="number"
                                value={toWalletId}
                                onChange={(e) => setTowalletId(e.target.value)}
                                placeholder="กรอก ID ผู้รับเงิน" 
                                className="w-full px-3.5 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-600 transition-all text-sm"
                                disabled={isSubmitting}/>
                            </div>

                            <div>
                                <label className="block text-xs font-medium text-slate-500 mb-1">จำนวนเงิน (THB)</label>
                                <div className="relative">
                                    <span className="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400 text-sm font-semibold">฿</span>
                                    <input 
                                        type="number"
                                        value={amount}
                                        onChange={(e) => setAmount(e.target.value)}
                                        placeholder="0.00"
                                        step="0.01"
                                        className="w-full pl-8 pr-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-600 transition-all text-sm font-semibold"
                                        disabled={isSubmitting}/>
                                </div>
                            </div>

                            <button 
                            type="submit"
                            disabled={isSubmitting}
                            className="w-full bg-emerald-600 hover:bg-emerald-700 disabled:bg-slate-300 text-white font-medium py-2.5 rounded-xl transition-all flex items-center justify-center gap-1.5 text-sm mt-2 shadow-md shadow-emerald-600/10"
                            >
                                {isSubmitting ? 'กำลังประมวลผล...' : 'ยืนยันการโอนเงิน'}<ArrowRight size={16}/>
                            </button>
                        </form>
                    </div>
                </div>


                {/* คอลัมทางขวา ตารางประวัติธุรกรรมล่าสุด */}
                <div className="md:col-span-2 bg-white p-6 rounded-2xl border border-slate-200 shadow-sm flex flex-col">
                    <div className="flex justify-between items-center mb-4">
                        <h3 className="text-base font-semibold text-slate-900">ประวัติธุรกรรมล่าสุด</h3>
                        <button
                            onClick={fetchData}
                            className="text-xs text-emerald-600 hover:text-emerald-700 font-medium flex items-center gap-1"
                            >
                                <RefreshCw size={12}/> รีเฟรชข้อมูล
                        </button>
                    </div>
                    {error && <p className="text-sm text-rose-500 mb-2">{error}</p>}

                    {/* ลิสต์รายการธุรกรรม */}
                    <div className="divide-y divide-slate-100 overflow-y-auto max-h-[400px]">
                        {transactions.length === 0 ? (
                            <p className="text-sm text-slate-400 text-center py-8">ยังไม่มีประวัติธุรกรรมในระบบ</p>
                        ) : (
                            transactions.map((tx) => {

                                // เช็คว่าเงินเข้าหรือเงินออกจากกระเป๋าเรา
                                const isIncome = tx.type === 'DEPOSIT' || (tx.type === 'TRANSFER' && tx.toWalletId === wallet?.id)

                                return(
                                    <div key={tx.id} className="py-3.5 flex justify-between items-center hover:bg-slate-50/50 px-2 rounded-xl transition-all">
                                        <div className="flex items-center gap-3">
                                            <div className={`p-2 rounded-xl ${
                                                isIncome ? 'bg-emerald-50 text-emerald-600'
                                                : 'bg-slate-100 text-slate-600'
                                            }`}>
                                                {isIncome ? <ArrowDownLeft size={18}/> : <ArrowUpRight size={18}/>}
                                            </div>

                                            <div>
                                                <p className="text-sm font-semibold text-slate-800">
                                                    {tx.type} {tx.type === 'TRANSFER' ? (isIncome ? `จาก ID: ${tx.fromWalletId}` : `ไปยัง ID: ${tx.toWalletId}`): ''}
                                                </p>

                                                <p className="text-xs text-slate-400">
                                                    {new Date(tx.createdAt).toLocaleString('th-TH')}
                                                </p>
                                            </div>
                                        </div>

                                        <div className="text-right">
                                            <p className={`text-sm font-bold ${
                                                isIncome ? 'text-emerald-600' : 'text-slate-800'
                                            }`}>
                                                {isIncome ? `+฿${tx.amount.toFixed(2)}` : `-฿${tx.amount.toFixed(2)}`}
                                            </p>
                                            <span className={`inline-block text-[10px] font-bold px-1.5 py-0.5 rounded ${
                                                tx.status === 'SUCCESS' ? 'bg-emerald-100 text-emerald-700' :
                                                tx.status === 'PENDING' ? 'bg-amber-100 text-amber-700' : 'bg-rose-100 text-rose-700'
                                            }`}>
                                                {tx.status}
                                            </span>
                                        </div>
                                    </div>
                                )
                            })
                        )}
                    </div>
                </div>
            </main>
            <Deposit
            isOpen={isDepositOpen}
            onClose={() => setIsDepositOpen(false)}
            onSuccess={fetchData}
        />
        </div>
        
    )
    
}