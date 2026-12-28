

export interface User {
    id: number;
    username: string;
    email: string;
    role: 'USER' | 'ADMIN';
}


export interface Wallet {
    id: number;
    userId: number;
    balance: number;
    currency: string;
}


export type TransactionType = 'TRANSFER' | 'DEPOSIT' | 'WITHDRAW';
export type TransactionStatus = 'PENDING' | 'SUCCESS' | 'FAILED';

export interface Transaction {
    id: number;
    fromWalletId: number | null;
    toWalletId: number | null;
    amount: number;
    type: TransactionType;
    status: TransactionStatus;
    createdAt: string;
    description?: string;
}


export interface TransferRequest {
    toWalletId: number;
    amount: number;
}


export interface AuthResponse{
    token: string;
    user: User;
}