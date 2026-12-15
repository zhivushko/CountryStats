@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package org.crossplatform.stats.platform

fun triggerBrowserDownload(fileName: String, content: String) {
    js(
        """
        const blob = new Blob([content], { type: 'application/json;charset=utf-8' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileName;
        document.body.appendChild(a);
        a.click();
        a.remove();
        URL.revokeObjectURL(url);
        """
    )
}
