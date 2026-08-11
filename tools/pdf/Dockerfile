FROM python:3.12-slim

RUN apt-get update \
    && apt-get install -y --no-install-recommends poppler-utils fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/* \
    && pip install --no-cache-dir reportlab==4.4.3 pdfplumber==0.11.7 pypdf==6.0.0 pillow==11.3.0

WORKDIR /workspace

CMD ["python", "tools/pdf/gerar_relatorio_pdf.py"]
