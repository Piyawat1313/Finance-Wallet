import axios from "axios";
import type { AuthResponse } from "../types";



// connect to backend
const api = axios.create({
    baseURL: 'http://localhost:8080/api/auth',
});


export const authApi = {

    // ระบบสมัครสมาชิก
    register: async (username: string, email: string, password: string) => {
        const response = await api.post('/register', {username, email, password});
        return response.data;
    },


    // ระบบเข้าสู่ระบบ 
    login: async(username: string, password: string): Promise<AuthResponse> => {
        const response = await api.post<AuthResponse>('/login', {username, password});
        return response.data;
    }
};