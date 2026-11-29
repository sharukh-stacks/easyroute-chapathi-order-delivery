const host = window.location.hostname;
const localApi = host === 'localhost' || host === '127.0.0.1';

// Locally Angular runs on 4200 and Spring Boot on 8081. In Docker, Spring Boot
// also serves the compiled Angular app, so the API shares the public origin.
export const environment = {
  apiUrl: localApi ? 'http://localhost:8081/api/v1' : '/api/v1'
};
