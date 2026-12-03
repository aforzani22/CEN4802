
import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL ||
    'http://host.docker.internal:8087';

const API = `${BASE_URL}/api/tasks`;

export const options = {
    vus: 10,
    duration: '30s',

    thresholds: {
        http_req_failed: ['rate<0.01'],
        http_req_duration: ['p(95)<500'],
        checks: ['rate>0.99'],
    },
};

export default function () {

    // Creates a task
    const created = http.post(
        API,
        JSON.stringify({
            title: `Performance Test ${__VU}-${__ITER}`
        }),
        {
            headers: {
                'Content-Type': 'application/json'
            }
        }
    );

    const success = check(created, {
        'task created': (r) => r.status === 201
    });

    if (!success) {
        sleep(1);
        return;
    }

    const id = created.json('id');

    try {
        // Retrieves task
        const tasks = http.get(API);

        check(tasks, {
            'task list retrieved': (r) => r.status === 200
        });

        // Complete the task
        const toggled = http.post(
            `${API}/${id}/toggle`, null
        );

        check(toggled, {
            'task completed': (r) =>
                r.status === 200 &&
                r.json('completed') === true
        });

        // Test the statistics feature
        const summary = http.get(`${API}/summary`);

        check(summary, {
            'summary retrieved': (r) => r.status === 200,

            'summary counts consistent': (r) => {
                if (r.status !== 200) return false;

                const data = r.json();

                return data.total ===
                    data.completed + data.pending;
            }
        });

    } finally {
        // Delete the tasks created by this user
        const deleted = http.del(`${API}/${id}`);

        check(deleted, {
            'task deleted': (r) => r.status === 204
        });
    }

    sleep(0.25);
}
