(ns calorias.handler
  (:require [compojure.core :refer :all]
            [compojure.route :as route]
            [ring.middleware.defaults :refer [wrap-defaults api-defaults]]
            [ring.middleware.json :refer [wrap-json-body wrap-json-response]]
            [cheshire.core :as json]
            [calorias.db :as db]
            [calorias.transacoes :as transacoes]
            [calorias.external-api :as ext]
            [calorias.analise :as analise]))

(defn- como-json [conteudo & [status]]
  {:status  (or status 200)
   :headers {"Content-Type" "application/json; charset=utf-8"}
   :body    (json/generate-string conteudo)})

(defn- ->numero [cal]
  (cond
    (number? cal) cal
    (string? cal) (Double/parseDouble cal)
    :else 0))

(defn- calcular-saldo [transacoes]
  (reduce + 0 (map #(->numero (:calorias %)) transacoes)))

(defn- filtrar-por-periodo [transacoes inicio fim]
  (if (and inicio fim)
    (filter #(and (>= (compare (:data %) inicio) 0)
                  (<= (compare (:data %) fim) 0))
            transacoes)
    transacoes))

(defn- filtrar-por-tipo [transacoes tipo]
  (if (and tipo (not (empty? tipo)))
    (filter #(= (:tipo %) tipo) transacoes)
    transacoes))

;; GET /api/usuario
(defn- handle-get-usuario []
  (let [usuario (db/usuario)]
    (if usuario
      (como-json usuario)
      (como-json {:erro "Usuário não cadastrado"} 404))))

;; POST /api/usuario
(defn- handle-post-usuario [req]
  (let [dados (:body req)]
    (if (and (contains? dados :nome)
             (contains? dados :peso)
             (contains? dados :altura)
             (contains? dados :idade)
             (contains? dados :sexo))
      (como-json (db/registrar-usuario dados) 201)
      (como-json {:erro "Campos obrigatórios: nome, peso, altura, idade e sexo"} 422))))

;; POST /api/alimento
(defn- handle-post-alimento [req]
  (if-not (db/usuario)
    (como-json {:erro "Cadastre seus dados pessoais antes de registrar um alimento"} 422)
    (let [dados (:body req)
          transacao (assoc dados :tipo "alimento")]
      (if (transacoes/valida? transacao)
        (let [calorias (ext/buscar-calorias-alimento
                         (:nome transacao)
                         (:quantidade transacao))
              transacao-completa (assoc transacao :calorias calorias)]
          (como-json (db/registrar-transacao transacao-completa) 201))
        (como-json {:erro "Requisição inválida"} 422)))))

;; POST /api/exercicio
(defn- handle-post-exercicio [req]
  (if-not (db/usuario)
    (como-json {:erro "Cadastre seus dados pessoais antes de registrar um exercício"} 422)
    (let [dados (:body req)
          usuario (db/usuario)
          peso (or (:peso usuario) 70)
          transacao (assoc dados :tipo "exercicio")]
      (if (transacoes/valida? transacao)
        (let [calorias (ext/buscar-calorias-exercicio
                         (:nome transacao)
                         (:duracao transacao)
                         peso)
              transacao-completa (assoc transacao :calorias (- calorias))]
          (como-json (db/registrar-transacao transacao-completa) 201))
        (como-json {:erro "Requisição inválida"} 422)))))

;; GET /api/extrato
(defn- handle-get-extrato [inicio fim tipo]
  (let [todas (db/transacoes)
        filtradas (-> todas
                      (filtrar-por-periodo inicio fim)
                      (filtrar-por-tipo tipo))]
    (como-json {:transacoes filtradas})))

;; GET /api/saldo
(defn- handle-get-saldo [inicio fim]
  (let [todas (db/transacoes)
        filtradas (filtrar-por-periodo todas inicio fim)]
    (como-json {:saldo (calcular-saldo filtradas)})))

;; GET /api/dashboard
(defn- handle-get-dashboard []
  (let [todas (db/transacoes)
        usuario (db/usuario)
        hoje (.format (java.time.LocalDate/now)
                      (java.time.format.DateTimeFormatter/ofPattern "yyyy-MM-dd"))
        hoje-transacoes (filter #(= (:data %) hoje) todas)
        alimentos-hoje (filter #(= (:tipo %) "alimento") hoje-transacoes)
        exercicios-hoje (filter #(= (:tipo %) "exercicio") hoje-transacoes)
        recentes (take 5 (reverse todas))
        consumo (calcular-saldo alimentos-hoje)
        gasto (Math/abs (calcular-saldo exercicios-hoje))
        saldo (- consumo gasto)
        tmb (analise/calcular-tmb (or usuario {}))
        imc (analise/calcular-imc (or usuario {}))
        classificacao-imc (analise/classificar-imc imc)
        percentual (analise/analisar-percentual consumo tmb)
        dicas (analise/gerar-dicas saldo tmb consumo gasto)]
    (como-json {:usuario usuario
                :saldo_hoje saldo
                :consumo_hoje consumo
                :gasto_hoje gasto
                :transacoes_recentes recentes
                :total_transacoes (count todas)
                :tmb (int tmb)
                :imc (Double/parseDouble (.replace (format "%.1f" imc) "," "."))
                :classificacao_imc classificacao-imc
                :percentual_tmb percentual
                :dicas dicas})))

(defroutes app-routes
  (GET  "/api/usuario"   []                 (handle-get-usuario))
  (POST "/api/usuario"   req                (handle-post-usuario req))
  (POST "/api/alimento"  req                (handle-post-alimento req))
  (POST "/api/exercicio" req                (handle-post-exercicio req))
  (GET  "/api/extrato"   [inicio fim tipo]  (handle-get-extrato inicio fim tipo))
  (GET  "/api/saldo"     [inicio fim]       (handle-get-saldo inicio fim))
  (GET  "/api/dashboard" []                 (handle-get-dashboard))
  (route/not-found (como-json {:erro "Rota não encontrada"} 404)))

(def app
  (-> (wrap-defaults app-routes api-defaults)
      (wrap-json-body {:keywords? true})
      (wrap-json-response)))