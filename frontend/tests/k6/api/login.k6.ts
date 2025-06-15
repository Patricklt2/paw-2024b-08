import { check, sleep } from 'k6';
import http from 'k6/http';

export const options = {
    thresholds: {
        http_req_failed: [{ threshold: 'rate<0.01', abortOnFail: true }],
        http_req_duration: ['p(99)<1000'],
    },
    scenarios: {
        breaking: {
            executor: 'ramping-vus',
            stages: [
                { duration: '10s', target: 5 },
                { duration: '30s', target: 10 },
                { duration: '30s', target: 12 },
                { duration: '30s', target: 15 },
                { duration: '20s', target: 20 },
            ],
        },
    },
	cloud: {
		distribution: {
			brazil: { loadZone: 'amazon:br:sao paulo', percent: 100 }
		}
	},
};

export default function () {
    const url = 'http://pawserver.it.itba.edu.ar/paw-2024b-08/api/v1/users/login';
    const params = {
        headers: {
            'Authorization': 'Basic dGVzdC5hZG1pbjp0ZXN0LmFkbWluDQo='
        },
    };

    const res = http.post(url, null, params);

    check(res, {
        'response code was 200': (res) => res.status == 200,
    });

    sleep(1);
}
