importScripts('https://cdn.jsdelivr.net/npm/spark-md5@3.0.2/spark-md5.min.js');

self.onmessage = function(e) {
    const file = e.data;
    const chunkSize = 5 * 1024 * 1024; // 5MB 每片
    const totalChunks = Math.ceil(file.size / chunkSize);
    const spark = new SparkMD5.ArrayBuffer();
    const reader = new FileReaderSync();

    let currentChunk = 0;
    let lastProgress = 0;

    function loadNext() {
        if (currentChunk >= totalChunks) {
            self.postMessage({ type: 'complete', md5: spark.end() });
            return;
        }

        const start = currentChunk * chunkSize;
        const end = Math.min(start + chunkSize, file.size);

        try {
            const buffer = reader.readAsArrayBuffer(file.slice(start, end));
            spark.append(buffer);
            currentChunk++;

            // 每处理 10 个分片汇报一次进度，减少通信开销
            const progress = Math.round((currentChunk / totalChunks) * 100);
            if (progress !== lastProgress) {
                lastProgress = progress;
                self.postMessage({ type: 'progress', progress: progress });
            }

            // 用 setTimeout 0 让出线程，避免 Worker 假死
            setTimeout(loadNext, 0);
        } catch (err) {
            self.postMessage({ type: 'error', error: err.message });
        }
    }

    loadNext();
};