if (config.devServer) {
    config.devServer.port = 8080;
    config.devServer.client = Object.assign({}, config.devServer.client, {
        overlay: false
    });
}
