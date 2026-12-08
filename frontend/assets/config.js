window.PMS_CONFIG = {
  apiBaseUrl: (function () {
    const params = new URLSearchParams(window.location.search);
    if (params.get('api')) return params.get('api');
    const host = window.location.hostname || '127.0.0.1';
    const port = window.location.port === '8090' ? '8090' : '8090';
    return `${window.location.protocol}//${host}:${port}/api`;
  })()
};
