package com.example.lms.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GraphiQLController {

    @GetMapping(value = "/graphiql", produces = "text/html")
    public String graphiql() {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <title>GraphiQL</title>
                    <style>
                        body {
                            height: 100%;
                            margin: 0;
                            width: 100%;
                            overflow: hidden;
                        }

                        #graphiql {
                            height: 100vh;
                        }
                    </style>
                    <script src="https://cdn.jsdelivr.net/npm/react@18/umd/react.production.min.js" crossorigin></script>
                    <script src="https://cdn.jsdelivr.net/npm/react-dom@18/umd/react-dom.production.min.js" crossorigin></script>
                    <script src="https://cdn.jsdelivr.net/npm/graphiql/graphiql.min.js" type="application/javascript"></script>
                    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/graphiql/graphiql.min.css" />
                    <script src="https://cdn.jsdelivr.net/npm/@graphiql/plugin-explorer/dist/index.umd.js" crossorigin></script>
                    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@graphiql/plugin-explorer/dist/style.css"/>
                </head>
                <body>
                <div id="graphiql">Loading...</div>
                <script>
                    const url = `${location.protocol}//${location.host}/graphql`;
                    const wsProtocol = location.protocol === 'https:' ? 'wss:' : 'ws:';
                    const subscriptionUrl = `${wsProtocol}//${location.host}/graphql`;
                    const gqlFetcher = GraphiQL.createFetcher({'url': url, 'subscriptionUrl': subscriptionUrl});
                    const explorerPlugin = GraphiQLPluginExplorer.explorerPlugin();
                    ReactDOM.render(
                        React.createElement(GraphiQL, {
                            fetcher: gqlFetcher,
                            defaultVariableEditorOpen: true,
                            headerEditorEnabled: true,
                            shouldPersistHeaders: true,
                            plugins: [explorerPlugin]
                        }),
                        document.getElementById('graphiql')
                    );
                </script>
                </body>
                </html>
                """;
    }
}
