import http from 'k6/http';
import { check, sleep } from 'k6';
import exec from 'k6/execution';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const USERS = 3;

export const options = {
  scenarios: {
    smoke: {
      executor: 'constant-vus',
      vus: USERS,
      duration: '30s',
    },
  },
  thresholds: {
    checks: ['rate==1'],
  },
};

export function setup() {
  const tokens = [];

  for (let user = 1; user <= USERS; user += 1) {
    const email = `user${String(user).padStart(4, '0')}@experimento.local`;
    const response = http.post(
      `${BASE_URL}/auth/login`,
      JSON.stringify({ email, password: 'Experimento123!' }),
      { headers: { 'Content-Type': 'application/json' } },
    );
    const authenticated = check(response, {
      'login retorna 200': (res) => res.status === 200,
      'login retorna token': (res) => Boolean(res.json('token')),
    });

    if (!authenticated) {
      throw new Error(`Falha no login de ${email}: HTTP ${response.status}`);
    }

    tokens.push(response.json('token'));
  }

  return { tokens };
}

export default function (data) {
  const userIndex = exec.vu.idInTest - 1;
  const headers = {
    Authorization: `Bearer ${data.tokens[userIndex]}`,
    'Content-Type': 'application/json',
  };
  const productId = userIndex + 1;

  const clearResponse = http.del(
    `${BASE_URL}/cart/items`,
    null,
    { headers, tags: { name: 'prep' } },
  );
  check(clearResponse, {
    'cart/items retorna 204': (res) => res.status === 204,
    'cart/items não retorna 5xx': (res) => res.status < 500,
  });

  const addResponse = http.post(
    `${BASE_URL}/cart/add`,
    JSON.stringify({ productId, quantity: 1 }),
    { headers },
  );
  check(addResponse, {
    'cart/add retorna 200': (res) => res.status === 200,
    'cart/add não retorna 5xx': (res) => res.status < 500,
  });

  const orderResponse = http.post(
    `${BASE_URL}/orders/place`,
    null,
    { headers },
  );
  check(orderResponse, {
    'orders/place retorna 201': (res) => res.status === 201,
    'orders/place não retorna 5xx': (res) => res.status < 500,
  });

  sleep(1);
}
