from fastapi import FastAPI

app = FastAPI(title="PrivMed internal API", docs_url=None, redoc_url=None, openapi_url=None)


@app.get("/internal/v1/health")
def health() -> dict[str, str]:
    return {"status": "UP"}
