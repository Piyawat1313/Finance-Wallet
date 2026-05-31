import { useState } from "react";
import { walletApi } from "../api/walletApi";
import { X, ArrowDownLeft } from "lucide-react";



interface DepositProps {
    isOpen: boolean;
    onClose: () => void;
    onSuccess: () => void;
}


export default function Deposit({ isOpen, onClose, onSuccess}: DepositProps)  {
    const [Amount, setAmount] = useState<string>('');
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);

    // ถ้าไม่ได้สั่งให้เปิด ไม่ต้องแสดงขึ้นมา
    if(!isOpen) return null;    

    // ปุ่มลัดสำหรับเลือกจำนวนเงิน
    const quickAmounts = [100, 200, 500, 1000, 5000];

    const handleDeposit = async(e: React.FormEvent) => {
        e.preventDefault();
        setError(null);
        const amount = Number(Amount);

        // ตรวจสอบจำนวนเงินและข้อมูลทั้งหมดก่อนส่งไปหลังบ้าน
        if(!amount || amount <= 0){
            setError('กรุณากรอกจำนวนเงินที่ต้องการฝากให้ถูกต้อง');
            return;
        }

        try {
            setIsLoading(true);
            
            // ยิง API ไปยังหลังบ้าน
            await walletApi.depositMoney(amount);

            alert(`ฝากเงินสำเร็จจำนวน ฿${amount.toLocaleString()} เรียบร้อยแล้ว!`);
            setAmount('');
            onSuccess();    //ให้หน้าหลักอัปเดตยอดเงิน
            onClose();  //ปิดหน้าต่าง


        } catch (err: any) {
            setError(err.response?.data?.message || 'การฝากเงินล้มเหลว กรุณาลองใหม่อีกครั้ง');   
        }finally{
            setIsLoading(false);
        }
    };


    return (
        <div className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm flex items-center justify-center z-50 animate-fadeIn">
            <div className="bg-white w-full max-w-sm rounded-2xl border border-slate-200 shadow-2xl overflow-hidden relative">

                {/* หัวข้อและปุ่มเปิด */}
                <div className="flex justify-between items-center p-4 border-b border-slate-100">
                    <h3 className="font-bold text-slate-900 flex items-center gap-1.5 text-base">
                        <span className="p-1.5 bg-emerald-50 text-emerald-600 rounded-lg"><ArrowDownLeft size={16}/></span>
                        ฝากเงิน
                    </h3>
                    <button onClick={onClose} className="text-slate-400 hover:text-slate-600 transition-all">
                        <X size={18}/>
                    </button>
                </div>

                {/* ฟอร์มฝากเงิน */}
                <form onSubmit={handleDeposit} className="p-5 flex flex-col gap-4">
                    {error && (
                        <div className="bg-rose-50 border border-rose-200 text-rose-600 text-xs p-2.5 rounded-xl font-medium">
                            {error}
                        </div>
                    )}

                    <div>
                        <label className="block text-xs font-medium text-slate-500 mb-1.5">จำนวนเงินที่ต้องการฝาก (THB)</label>
                        <div className="relative">
                            <span className="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400 text-sm font-semibold">฿</span>
                            <input 
                                type="number"
                                value={Amount}
                                onChange={(e) => setAmount(e.target.value)}
                                placeholder="0.00"
                                step="0.01"
                                disabled={isLoading}
                                className="w-full pl-8 pr-3.5 py-2.5 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-emerald-500/20 focus:border-emerald-600 transition-all text-base font-bold text-slate-800"
                                />
                        </div>
                    </div>

                    {/* ปุ่มลัดจำนวนเงิน */}
                    <div className="grid grid-cols-4 gap-2">
                        {quickAmounts.map((amt) => (
                            <button
                                key={amt}
                                type="button"
                                onClick={() => setAmount(amt.toString())}
                                disabled={isLoading}
                                className="py-1.5 border border-slate-200 hover:border-emerald-500 hover:bg-emerald-50/50 text-slate-600 hover:text-emerald-600 text-xs font-semibold rounded-lg transition-all"
                                >
                                    +{amt}
                            </button>
                        ))}
                    </div>

                    {/* ปุ่มกดยืนยัน */}
                    <button
                        type="submit"
                        disabled={isLoading}
                        className="w-full bg-emerald-600 hover:bg-emerald-700 disabled:bg-slate-200 text-white font-medium py-2.5 rounded-xl transition-all text-sm mt-2 shadow-md shadow-emerald-600/10 flex items-center justify-center gap-1"
                        >
                            {isLoading ? 'กำลังประมวลผล...' : 'ยืนยันการฝากเงิน'}
                    </button>
                </form>
            </div>
        </div>
    );
}