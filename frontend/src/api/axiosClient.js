import axios from 'axios';
import { msalInstance, loginRequest } from '../authConfig';

const axiosClient = axios.create({
    baseURL: import.meta.env?.VITE_API_URL || 'http://localhost:8080/api',
    headers: {
        'Content-Type': 'application/json'
    }
});

// Interceptor para peticiones HTTP: adjuntar token JWT de Azure AD automaticamente
axiosClient.interceptors.request.use(
    async (config) => {
        let account = msalInstance.getActiveAccount();
        if (!account) {
            const accounts = msalInstance.getAllAccounts();
            if (accounts.length > 0) {
                account = accounts[0];
                msalInstance.setActiveAccount(account);
            }
        }

        const isPublicEndpoint = config.url && (config.url.includes('/public/') || config.url.includes('/public'));
        if (account && !isPublicEndpoint) {
            try {
                const response = await msalInstance.acquireTokenSilent({
                    ...loginRequest,
                    account: account
                });
                
                if (response?.accessToken) {
                    config.headers.Authorization = `Bearer ${response.accessToken}`;
                }
            } catch (error) {
                console.warn('No se pudo obtener el token silenciosamente:', error);
                // Si la interaccion es requerida, el flujo de UI puede manejar la reautenticacion
            }
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

export default axiosClient;

