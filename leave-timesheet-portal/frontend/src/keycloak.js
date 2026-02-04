import Keycloak from "keycloak-js";

const keycloak = new Keycloak({
  url: "http://localhost:8080",
  realm: "leave-timesheet",
  clientId: "ltp-frontend"
});

export default keycloak;
