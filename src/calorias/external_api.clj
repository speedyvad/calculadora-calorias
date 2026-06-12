(ns calorias.external-api
  (:require [clj-http.client :as http]
            [cheshire.core :as json]))

;; Lê a chave da variável de ambiente (nunca coloque no código!)
(def ^:private api-key (System/getenv "API_NINJAS_KEY"))

(def ^:private base-url "https://api.api-ninjas.com/v1")

;; Busca calorias de um alimento na API Ninjas
;; Retorna as calorias ou 100 como valor padrão se falhar
(defn buscar-calorias-alimento [nome quantidade]
  (try
    (let [resposta (http/get (str base-url "/nutrition")
                             {:headers {"X-Api-Key" api-key}
                              :query-params {"query" (str quantidade "g " nome)}
                              :as :json})
          itens (get-in resposta [:body])]
      (if (empty? itens)
        100
       (reduce + 0 (map #(let [cal (or (get % :calories) (get % :calories_per_100g) 0)]
                    (if (number? cal) cal (Double/parseDouble (str cal))))
                 itens))))
    (catch Exception _ 100)))

;; Busca calorias gastas em um exercício na API Ninjas
;; Retorna as calorias ou (* 5 duracao) como valor padrão se falhar
(defn buscar-calorias-exercicio [nome duracao peso]
  (try
    (let [resposta (http/get (str base-url "/caloriesburned")
                             {:headers {"X-Api-Key" api-key}
                              :query-params {"activity" nome
                                             "duration" duracao
                                             "weight" peso}
                              :as :json})
          itens (get-in resposta [:body])]
      (if (empty? itens)
        (* 5 duracao)
        (get (first itens) :total_calories (* 5 duracao))))
    (catch Exception _ (* 5 duracao))))