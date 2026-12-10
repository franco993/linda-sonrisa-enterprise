from pydantic_settings import BaseSettings, SettingsConfigDict

class Settings(BaseSettings):
    database_url: str = "mysql+pymysql://root:Rheu1sjx8$@localhost:3306/linda_sonrisa"
    app_title: str = "Clínica Linda Sonrisa - Bodega & Analítica API"

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

settings = Settings()