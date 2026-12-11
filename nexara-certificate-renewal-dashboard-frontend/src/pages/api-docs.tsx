import SwaggerUI from "swagger-ui-react";
import "swagger-ui-react/swagger-ui.css";
import spec from "../../docs/openapi.json";

export default function APIDocsPage() {
  return <SwaggerUI spec={spec} />;
}
