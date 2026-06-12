(defproject calorias "0.1.0-SNAPSHOT"
  :description "Calculadora de Calorias - Programação Funcional UNIFOR"
  :url "http://example.com/FIXME"
  :min-lein-version "2.0.0"

  :dependencies [[org.clojure/clojure "1.11.1"]
                 ;; Back-end
                 [compojure "1.7.1"]
                 [ring/ring-defaults "0.3.4"]
                 [ring/ring-json "0.5.1"]
                 [ring/ring-jetty-adapter "1.9.0"]
                 [cheshire "5.12.0"]
                 [clj-http "3.12.3"]
                 ;; Front-end
                 [hiccup "1.0.5"]
                 [ring/ring-core "1.9.0"]]

  :plugins [[lein-ring "0.12.6"]]

  :ring {:handler calorias.handler/app}

  :profiles
  {:dev {:dependencies [[javax.servlet/servlet-api "2.5"]
                        [ring/ring-mock "0.4.0"]]}})