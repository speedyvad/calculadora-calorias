(ns calorias.analise)

;; Calcula a Taxa Metabólica Basal (Harris-Benedict)
;; Quantidade de calorias que o corpo precisa por dia em repouso
(defn calcular-tmb [usuario]
  (let [{:keys [peso altura idade sexo]} usuario]
    (if (and peso altura idade sexo)
      (if (= sexo "masculino")
        (+ 88.36 (* 13.4 peso) (* 4.8 altura) (* -5.7 idade))
        (+ 447.6 (* 9.2 peso)  (* 3.1 altura) (* -4.3 idade)))
      0)))

;; Calcula o IMC
(defn calcular-imc [usuario]
  (let [{:keys [peso altura]} usuario]
    (if (and peso altura (> altura 0))
      (let [altura-m (/ altura 100.0)]
        (/ peso (* altura-m altura-m)))
      0)))

;; Classifica o IMC
(defn classificar-imc [imc]
  (cond
    (< imc 18.5) {:status "Abaixo do peso"    :cor "azul"}
    (< imc 25.0) {:status "Peso normal"        :cor "verde"}
    (< imc 30.0) {:status "Sobrepeso"          :cor "laranja"}
    :else        {:status "Obesidade"          :cor "vermelho"}))

;; Gera dicas personalizadas usando filter — função de ordem superior
(defn gerar-dicas [saldo tmb consumo gasto]
  (filter some?
    (list
      (when (and (> tmb 0) (> saldo (* tmb 1.2)))
        "🔴 Consumo acima do ideal hoje. Prefira vegetais, proteínas magras e evite ultraprocessados.")
      (when (and (> tmb 0) (< consumo (* tmb 0.5)) (> consumo 0))
        "🟡 Consumo abaixo da necessidade. Inclua ovos, frango, atum ou leguminosas nas refeições.")
      (when (= consumo 0)
        "🍽️ Você ainda não registrou nenhum alimento hoje. Lembre-se de registrar suas refeições!")
      (when (= gasto 0)
        "💪 Que tal se exercitar hoje? 30min de caminhada queimam aproximadamente 150 kcal.")
      (when (and (> consumo 0) (> gasto (* consumo 0.3)))
        "🏆 Ótimo trabalho! Você teve um gasto calórico significativo hoje.")
      (when (and (> tmb 0) (>= consumo (* tmb 0.8)) (<= consumo (* tmb 1.1)))
        "✅ Consumo dentro do ideal! Continue mantendo esse equilíbrio.")
      (when (< saldo 0)
        "🔥 Você está em déficit calórico hoje — ótimo para perda de peso controlada!"))))

;; Analisa o percentual em relação à TMB
(defn analisar-percentual [consumo tmb]
  (if (> tmb 0)
    (int (* 100 (/ consumo tmb)))
    0))