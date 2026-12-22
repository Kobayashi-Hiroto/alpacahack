# NOTE: This hash is pinned to keep llama.cpp inference reproducible.
FROM ghcr.io/ggml-org/llama.cpp:server-b13449@sha256:b5197d09c3a2c93bd2b8348b4e9c1080975213ed101f3af1b96276f27ab9a30b
ADD --chmod=0444 --checksum=sha256:00fe7986ff5f6b463e62455821146049db6f9313603938a70800d1fb69ef11a4 \
    https://huggingface.co/unsloth/Qwen3.5-4B-GGUF/resolve/e87f176479d0855a907a41277aca2f8ee7a09523/Qwen3.5-4B-Q4_K_M.gguf /model.gguf
USER nobody:nogroup
CMD ["-m", "/model.gguf", "-t", "8", "-c", "2048", "-np", "1", "--reasoning", "off", "--no-webui"]
