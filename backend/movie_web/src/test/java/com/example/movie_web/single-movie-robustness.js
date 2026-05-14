import http from "k6/http";
import { check, sleep } from "k6";
import { Rate } from "k6/metrics";

const BASE_URL = __ENV.BASE_URL || "https://localhost:8080";
const VALID_ID = "tt0429216";
const INVALID_ID = "tt0000000";

const unexpectedFailRate = new Rate("unexpected_fail_rate");

const BASE_URL = __ENV.BASE_URL || 'https://localhost:8080';
const VALID_ID = 'tt0429216';
const INVALID_ID = 'tt0000000';

const unexpectedFailRate = new Rate('unexpected_fail_rate');

export const options = {
  insecureSkipTLSVerify: true,

  vus: 200,
  duration: '2m',

  thresholds: {
    unexpected_fail_rate: ["rate<0.01"],
    http_req_duration: ["p(95)<2500"],
  },
};

export default function () {
  const useInvalid = Math.random() < 0.1;
  const movieId = useInvalid ? INVALID_ID : VALID_ID;

  const res = http.get(`${BASE_URL}/api/v1/movies/movies/${movieId}`, {
    headers: { Accept: "application/json" },
  });

  let ok;

  if (useInvalid) {
    ok = check(res, {
      "invalid -> status 404": (r) => r.status === 404,
      "invalid -> JSON message": (r) => {
        try {
          return r.json().message === "Movie not found";
        } catch {
          return false;
        }
      },
    });
  } else {
    ok = check(res, {
      "valid -> status 200": (r) => r.status === 200,
      "valid -> id matches": (r) => {
        try {
          return r.json().id === VALID_ID;
        } catch {
          return false;
        }
      },
    });
  }

  unexpectedFailRate.add(!ok);

  sleep(0.2);
}
