(ns calorias.transacoes)

;; Verifica se tem nome válido
(defn- nome-valido? [t]
  (and (contains? t :nome)
       (string? (:nome t))
       (not (empty? (:nome t)))))

;; Verifica se tem data válida
(defn- data-valida? [t]
  (and (contains? t :data)
       (string? (:data t))
       (not (empty? (:data t)))))

;; Verifica se o tipo é alimento ou exercicio
(defn- tipo-valido? [t]
  (and (contains? t :tipo)
       (or (= "alimento" (:tipo t))
           (= "exercicio" (:tipo t)))))

;; Validação específica para alimento — precisa de quantidade
(defn- alimento-valido? [t]
  (if (= "alimento" (:tipo t))
    (and (contains? t :quantidade)
         (number? (:quantidade t))
         (pos? (:quantidade t)))
    true))

;; Validação específica para exercício — precisa de duração
(defn- exercicio-valido? [t]
  (if (= "exercicio" (:tipo t))
    (and (contains? t :duracao)
         (number? (:duracao t))
         (pos? (:duracao t)))
    true))

;; Função principal — valida tudo
(defn valida? [t]
  (and (nome-valido? t)
       (data-valida? t)
       (tipo-valido? t)
       (alimento-valido? t)
       (exercicio-valido? t)))