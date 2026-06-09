import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate } from 'k6/metrics';

const issueSuccess = new Rate('issue_success_rate');

export const options = {
  vus: 10,
  iterations: 300,  // 총 300번
};

const BASE_URL = __ENV.BASE_URL || 'http://127.0.0.1:52053';
const HEADERS = { 'Content-Type': 'application/json' };

export default function () {
  const payload = JSON.stringify({
    issuerId: 'issuer-001',
    recipientId: `recipient-${Math.floor(Math.random() * 1000)}`,
    badgeClassId: 'badge-class-001',
    payload: {},
  });

  const res = http.post(`${BASE_URL}/api/v1/badges/issue`, payload, { headers: HEADERS });

  check(res, { 'status 202': (r) => r.status === 202 });
  issueSuccess.add(res.status === 202);

  sleep(1);
}
