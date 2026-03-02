import http from "k6/http";
import { check, sleep } from "k6";

export const options = {
  vus: 200,        
  duration: "2m",   
  thresholds: {
    http_req_failed: ["rate<0.01"],     
    http_req_duration: ["p(95)<400"],  
  },
};

const BASE_URL = "http://localhost:8080";
const MOVIE_ID = "tt0111161";

export default function () {
  const url = `${BASE_URL}/api/v1/movies/movies/${MOVIE_ID}`;

  const res = http.get(url, {
    headers: { Accept: "application/json" },
    tags: { name: "GET_single_movie" },
  });

  check(res, {
    "status is 200": (r) => r.status === 200,
    "is JSON": (r) => (r.headers["Content-Type"] || "").includes("application/json"),
    "id matches": (r) => {
      try {
        return r.json().id === MOVIE_ID;
      } catch {
        return false;
      }
    },
  });

  sleep(0.2);
}