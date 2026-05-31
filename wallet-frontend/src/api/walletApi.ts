import axios from "axios";
import type { Transaction, TransferRequest, Wallet } from "../types";


// เชื่อมต่อกับหลังบ้าน
const api = axios.create({
    baseURL: 'http://localhost:8080/api',
});


// interface สำหรับแนบ JWT Token
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');

    if(token && config.headers){
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});


export const walletApi = {
    
    // ดึงยอดเงินในกระเป๋าตัวเอง
    getProfileWallet: async (): Promise<Wallet> => {
        const response = await api.get<Wallet>('/wallets/me');
        return response.data;
    },

    // โอนเงินไปยังบัญชีอื่น
    transferMoney: async (data: TransferRequest): Promise<Transaction> => {
        const response = await api.post<Transaction>('/wallets/transfer', data);
        return response.data;
    },

    // ฟังก์ชั่นสำหรับฝากเงิน
    depositMoney: async (amount: number): Promise<any> => {
        // ยิง API ไปยังหลังบ้านของฝากเงิน
        const response = await api.post('/wallets/deposit', {amount});
        return response.data;
    },

    // ดึงประวัติธุรกรรม
    getTransactionHistory: async (page: number = 0, size: number = 10): Promise<{content: Transaction[]}> => {
        const response = await api.get<{ content: Transaction[]}>(`/transactions/history?page=${page}&size=${size}`);
        return response.data;
    }
};


export default api;
