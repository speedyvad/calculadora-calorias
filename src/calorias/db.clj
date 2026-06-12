(ns calorias.db)

;; O átomo é nosso banco de dados em memória
;; Guarda o usuário e todas as transações
(def registros
  (atom {:usuario nil
         :transacoes []}))

;; Retorna os dados do usuário
(defn usuario []
  (:usuario @registros))

;; Cadastra ou atualiza os dados do usuário
(defn registrar-usuario [dados]
  (swap! registros assoc :usuario dados)
  dados)

;; Retorna todas as transações
(defn transacoes []
  (:transacoes @registros))

;; Adiciona uma transação (alimento ou exercício)
(defn registrar-transacao [transacao]
  (let [colecao-atualizada (swap! registros update :transacoes conj transacao)]
    (merge transacao {:id (count (:transacoes colecao-atualizada))})))

;; Limpa todos os dados (útil para testes)
(defn limpar []
  (reset! registros {:usuario nil
                     :transacoes []}))