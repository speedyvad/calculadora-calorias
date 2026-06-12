(defproject frontend "0.1.0-SNAPSHOT"
  :description "Calculadora de Calorias - Front-end"
  :min-lein-version "2.0.0"

  :dependencies [[org.clojure/clojure "1.11.1"]
                 [ring/ring-core "1.9.0"]
                 [ring/ring-jetty-adapter "1.9.0"]
                 [ring/ring-defaults "0.3.4"]
                 [compojure "1.7.1"]
                 [hiccup "1.0.5"]
                 [clj-http "3.12.3"]
                 [cheshire "5.12.0"]]

  :plugins [[lein-ring "0.12.6"]]

  :ring {:handler frontend.core/app}

  :main frontend.core

  :profiles
  {:dev {:dependencies [[javax.servlet/servlet-api "2.5"]]}})