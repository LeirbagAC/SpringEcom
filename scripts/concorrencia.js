import http from 'k6/http';
import { check } from 'k6';
import exec from 'k6/execution';
import { Counter } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const USERS = 50;
const criados = new Counter('pedidos_201');

export const options = {
    scenarios: {
        corrida: { executor: 'shared-iterations', vus: USERS, iterations: 200, maxDuration: '2m' },
    },
};

export function setup() {
    const tokens = [];
    for (let u = 1; u <= USERS; u++) {
        const email = `user${String(u).padStart(4, '0')}@experimento.local`;
        const r = http.post(`${BASE_URL}/auth/login`,
            JSON.stringify({ email, password: 'Experimento123!' }),
            { headers: { 'Content-Type': 'application/json' } });
        tokens.push(r.json('token'));
    }
    return { tokens };
}

export default function (data) {
    const h = { Authorization: `Bearer ${data.tokens[exec.vu.idInTest - 1]}`, 'Content-Type': 'application/json' };
    http.del(`${BASE_URL}/cart/items`, null, { headers: h });
    http.post(`${BASE_URL}/cart/add`, JSON.stringify({ productId: 1, quantity: 1 }), { headers: h });
    const r = http.post(`${BASE_URL}/orders/place`, null, { headers: h });
    if (r.status === 201) criados.add(1);
    check(r, { 'sem 5xx': (x) => x.status < 500 });
}