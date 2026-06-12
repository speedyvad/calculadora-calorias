(ns frontend.core
  (:require [compojure.core :refer :all]
            [compojure.route :as route]
            [ring.adapter.jetty :refer [run-jetty]]
            [ring.middleware.defaults :refer [wrap-defaults site-defaults]]
            [ring.middleware.params :refer [wrap-params]]
            [hiccup.core :refer [html]]
            [hiccup.page :refer [html5]]
            [clj-http.client :as http]
            [cheshire.core :as json]))

(def ^:private api-url "http://localhost:3000")

(defn- api-get [endpoint]
  (try
    (-> (http/get (str api-url endpoint)
                  {:as :json :throw-exceptions false})
        :body)
    (catch Exception _ nil)))

(defn- api-post [endpoint dados]
  (try
    (-> (http/post (str api-url endpoint)
                   {:body (json/generate-string dados)
                    :content-type :json
                    :as :json
                    :throw-exceptions false})
        :body)
    (catch Exception _ nil)))

(def ^:private alimentos-sugeridos
  ["apple" "avocado" "banana" "beans" "beef" "bread" "broccoli"
   "carrot" "cheese" "chicken breast" "corn" "egg" "grape"
   "hamburger" "lettuce" "milk" "oatmeal" "orange" "pasta"
   "peanut butter" "pizza" "potato" "rice" "salmon" "shrimp"
   "strawberry" "tofu" "tomato" "tuna" "yogurt"])

(def ^:private exercicios-sugeridos
  ["basketball" "boxing" "cycling" "dancing" "golf" "hiking"
   "jumping rope" "rowing" "running" "soccer" "stairs" "swimming"
   "tennis" "volleyball" "walking" "weight lifting" "yoga"])

(defn- estilos []
  "
  @import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap');
  * { box-sizing: border-box; margin: 0; padding: 0; }
  body { font-family: 'Inter', sans-serif; background: linear-gradient(135deg, #f0f4f8 0%, #e8f5e9 100%); min-height: 100vh; color: #2d3748; }
  nav { background: linear-gradient(90deg, #1b4332, #2d6a4f); padding: 1rem 2rem; display: flex; align-items: center; gap: 0.5rem; box-shadow: 0 2px 10px rgba(0,0,0,0.2); position: sticky; top: 0; z-index: 100; flex-wrap: wrap; }
  nav .brand { color: white; font-size: 1.2rem; font-weight: 700; margin-right: auto; }
  nav a { color: rgba(255,255,255,0.85); text-decoration: none; font-size: 0.9rem; padding: 0.4rem 0.8rem; border-radius: 20px; transition: all 0.2s; }
  nav a:hover { background: rgba(255,255,255,0.2); color: white; }
  .container { max-width: 1000px; margin: 2rem auto; padding: 0 1.5rem; }
  h1 { font-size: 1.8rem; font-weight: 700; color: #1b4332; margin-bottom: 1.5rem; }
  h2 { font-size: 1.1rem; font-weight: 600; color: #2d6a4f; margin-bottom: 1rem; }
  h3 { font-size: 1rem; font-weight: 600; color: #2d6a4f; margin-bottom: 0.5rem; }
  .card { background: white; border-radius: 16px; padding: 1.5rem; box-shadow: 0 4px 20px rgba(0,0,0,0.07); margin-bottom: 1.5rem; animation: slideUp 0.4s ease; }
  @keyframes slideUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
  .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 1rem; margin-bottom: 1.5rem; }
  .stat-card { background: white; border-radius: 16px; padding: 1.5rem; text-align: center; box-shadow: 0 4px 20px rgba(0,0,0,0.07); animation: slideUp 0.4s ease; transition: transform 0.2s; }
  .stat-card:hover { transform: translateY(-4px); }
  .stat-icon { font-size: 2rem; margin-bottom: 0.5rem; }
  .stat-value { font-size: 1.6rem; font-weight: 700; margin-bottom: 0.2rem; }
  .stat-label { font-size: 0.8rem; color: #718096; font-weight: 500; }
  .verde { color: #2d6a4f; } .vermelho { color: #e53e3e; } .azul { color: #3182ce; } .laranja { color: #dd6b20; } .roxo { color: #6b46c1; }
  .form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 1rem; }
  .form-group { margin-bottom: 1rem; }
  label { display: block; font-size: 0.85rem; font-weight: 600; color: #4a5568; margin-bottom: 0.4rem; }
  input, select { width: 100%; padding: 0.7rem 1rem; border: 2px solid #e2e8f0; border-radius: 10px; font-size: 0.95rem; font-family: 'Inter', sans-serif; transition: border-color 0.2s; outline: none; }
  input:focus, select:focus { border-color: #2d6a4f; }
  .btn { background: linear-gradient(135deg, #2d6a4f, #40916c); color: white; border: none; padding: 0.75rem 1.5rem; border-radius: 10px; cursor: pointer; font-size: 0.95rem; font-weight: 600; font-family: 'Inter', sans-serif; transition: all 0.2s; box-shadow: 0 2px 8px rgba(45,106,79,0.3); }
  .btn:hover { transform: translateY(-1px); box-shadow: 0 4px 12px rgba(45,106,79,0.4); }
  table { width: 100%; border-collapse: collapse; }
  th { background: linear-gradient(90deg, #1b4332, #2d6a4f); color: white; padding: 0.8rem 1rem; text-align: left; font-size: 0.85rem; font-weight: 600; }
  th:first-child { border-radius: 8px 0 0 0; } th:last-child { border-radius: 0 8px 0 0; }
  td { padding: 0.8rem 1rem; border-bottom: 1px solid #f0f4f8; font-size: 0.9rem; }
  tr:hover td { background: #f7fafc; }
  .tag { padding: 0.25rem 0.7rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; }
  .tag-alimento { background: #c6f6d5; color: #276749; }
  .tag-exercicio { background: #fed7d7; color: #9b2335; }
  .alerta-sucesso { background: #c6f6d5; border-left: 4px solid #38a169; color: #276749; padding: 1rem 1.2rem; border-radius: 8px; margin-bottom: 1rem; animation: slideUp 0.3s ease; font-weight: 500; }
  .alerta-erro { background: #fed7d7; border-left: 4px solid #e53e3e; color: #9b2335; padding: 1rem 1.2rem; border-radius: 8px; margin-bottom: 1rem; font-weight: 500; }
  .alerta-info { background: #bee3f8; border-left: 4px solid #3182ce; color: #2c5282; padding: 1rem 1.2rem; border-radius: 8px; margin-bottom: 1rem; font-weight: 500; }
  .alerta-aviso { background: #fefcbf; border-left: 4px solid #d69e2e; color: #744210; padding: 1rem 1.2rem; border-radius: 8px; margin-bottom: 1rem; font-weight: 500; }
  .barra-container { background: #e2e8f0; border-radius: 8px; height: 14px; overflow: hidden; margin-top: 0.3rem; }
  .barra-consumo { height: 100%; background: linear-gradient(90deg, #38a169, #68d391); border-radius: 8px; transition: width 1s ease; }
  .barra-gasto { height: 100%; background: linear-gradient(90deg, #e53e3e, #fc8181); border-radius: 8px; transition: width 1s ease; }
  .barra-tmb { height: 100%; background: linear-gradient(90deg, #3182ce, #63b3ed); border-radius: 8px; transition: width 1s ease; }
  .historico-item { display: flex; align-items: center; gap: 1rem; padding: 0.8rem 0; border-bottom: 1px solid #f0f4f8; animation: slideUp 0.3s ease; }
  .historico-item:last-child { border-bottom: none; }
  .historico-icon { width: 42px; height: 42px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 1.2rem; flex-shrink: 0; }
  .icon-alimento { background: #c6f6d5; } .icon-exercicio { background: #fed7d7; }
  .historico-info { flex: 1; }
  .historico-nome { font-weight: 600; font-size: 0.95rem; }
  .historico-data { font-size: 0.8rem; color: #718096; }
  .historico-cal { font-weight: 700; font-size: 1rem; }
  .saldo-grande { font-size: 3rem; font-weight: 800; text-align: center; padding: 1rem 0; animation: pulse 2s infinite; }
  @keyframes pulse { 0%, 100% { transform: scale(1); } 50% { transform: scale(1.03); } }
  .hero { background: linear-gradient(135deg, #1b4332, #2d6a4f, #40916c); color: white; border-radius: 16px; padding: 2rem; margin-bottom: 1.5rem; animation: slideUp 0.4s ease; }
  .hero h1 { color: white; margin-bottom: 0.5rem; }
  .hero p { color: rgba(255,255,255,0.85); font-size: 1rem; }
  .acoes-rapidas { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 1rem; margin-bottom: 1.5rem; }
  .acao-card { background: white; border-radius: 16px; padding: 1.2rem; text-align: center; text-decoration: none; color: #2d3748; box-shadow: 0 4px 20px rgba(0,0,0,0.07); transition: all 0.2s; animation: slideUp 0.4s ease; }
  .acao-card:hover { transform: translateY(-4px); box-shadow: 0 8px 25px rgba(0,0,0,0.12); }
  .acao-icon { font-size: 2rem; margin-bottom: 0.5rem; }
  .acao-label { font-size: 0.85rem; font-weight: 600; color: #4a5568; }
  .dica-item { display: flex; align-items: flex-start; gap: 0.8rem; padding: 0.8rem 0; border-bottom: 1px solid #f0f4f8; font-size: 0.9rem; line-height: 1.5; }
  .dica-item:last-child { border-bottom: none; }
  .imc-badge { display: inline-block; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.85rem; font-weight: 700; }
  .imc-verde { background: #c6f6d5; color: #276749; }
  .imc-azul { background: #bee3f8; color: #2c5282; }
  .imc-laranja { background: #feebc8; color: #744210; }
  .imc-vermelho { background: #fed7d7; color: #9b2335; }
  .pill-list { display: flex; flex-wrap: wrap; gap: 0.5rem; margin-top: 0.5rem; }
  .pill { background: #e2e8f0; color: #4a5568; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.82rem; font-weight: 500; }
  .pill-verde { background: #c6f6d5; color: #276749; }
  .pill-azul { background: #bee3f8; color: #2c5282; }
  .passo { display: flex; gap: 1rem; margin-bottom: 1rem; align-items: flex-start; }
  .passo-num { background: linear-gradient(135deg, #2d6a4f, #40916c); color: white; width: 28px; height: 28px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 0.8rem; font-weight: 700; flex-shrink: 0; margin-top: 0.1rem; }
  .passo-texto { font-size: 0.9rem; line-height: 1.5; }
  .como-usar-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 1.5rem; }
  .divider { border: none; border-top: 1px solid #e2e8f0; margin: 1rem 0; }
  @media (max-width: 600px) { .stats-grid { grid-template-columns: repeat(2, 1fr); } .saldo-grande { font-size: 2rem; } }
  ")

(defn- datalist-alimentos []
  [:datalist {:id "lista-alimentos"}
   (map #(vector :option {:value %}) alimentos-sugeridos)])

(defn- datalist-exercicios []
  [:datalist {:id "lista-exercicios"}
   (map #(vector :option {:value %}) exercicios-sugeridos)])

(defn- layout [titulo & conteudo]
  (html5
   [:head
    [:meta {:charset "utf-8"}]
    [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
    [:title (str "🥗 " titulo " — CalTracker")]
    [:style (estilos)]]
   [:body
    [:nav
     [:span.brand "🥗 CalTracker"]
     [:a {:href "/"} "🏠 Home"]
     [:a {:href "/usuario"} "👤 Perfil"]
     [:a {:href "/alimento"} "🍎 Alimento"]
     [:a {:href "/exercicio"} "🏃 Exercício"]
     [:a {:href "/extrato"} "📋 Extrato"]
     [:a {:href "/saldo"} "⚖️ Saldo"]
     [:a {:href "/como-usar"} "❓ Ajuda"]]
    [:div.container conteudo]]))

(defn- badge-imc [classificacao]
  (let [cor (:cor classificacao)
        status (:status classificacao)]
    [:span {:class (str "imc-badge imc-" cor)} status]))

(defn- pagina-home []
  (let [dash (api-get "/api/dashboard")
        usuario (:usuario dash)
        saldo (or (:saldo_hoje dash) 0)
        consumo (or (:consumo_hoje dash) 0)
        gasto (or (:gasto_hoje dash) 0)
        tmb (or (:tmb dash) 0)
        imc (or (:imc dash) 0)
        classificacao (or (:classificacao_imc dash) {:status "—" :cor "verde"})
        percentual (or (:percentual_tmb dash) 0)
        dicas (or (:dicas dash) [])
        recentes (or (:transacoes_recentes dash) [])
        total (or (:total_transacoes dash) 0)
        maximo (max consumo gasto 1)
        pct-consumo (int (* 100 (/ consumo maximo)))
        pct-gasto (int (* 100 (/ gasto maximo)))
        pct-tmb (min 100 (int (* 100 (/ consumo (max tmb 1)))))]
    (layout "Dashboard"
      [:div.hero
       [:h1 (str "Olá, " (or (:nome usuario) "visitante") "! 👋")]
       [:p "Acompanhe seu balanço calórico diário."]]

      [:div.stats-grid
       [:div.stat-card
        [:div.stat-icon "⚖️"]
        [:div.stat-value {:class (if (>= saldo 0) "verde" "vermelho")} (str saldo " kcal")]
        [:div.stat-label "Saldo hoje"]]
       [:div.stat-card
        [:div.stat-icon "🍎"]
        [:div.stat-value.verde (str consumo " kcal")]
        [:div.stat-label "Consumido hoje"]]
       [:div.stat-card
        [:div.stat-icon "🏃"]
        [:div.stat-value.vermelho (str gasto " kcal")]
        [:div.stat-label "Gasto hoje"]]
       [:div.stat-card
        [:div.stat-icon "🎯"]
        [:div.stat-value.azul (str tmb " kcal")]
        [:div.stat-label "Sua TMB diária"]]
       [:div.stat-card
        [:div.stat-icon "📊"]
        [:div.stat-value.roxo (str imc)]
        [:div.stat-label "IMC"]
        (badge-imc classificacao)]
       [:div.stat-card
        [:div.stat-icon "📈"]
        [:div.stat-value.laranja (str total)]
        [:div.stat-label "Total de registros"]]]

      [:div.card
       [:h2 "📊 Análise do dia"]
       [:div {:style "margin-bottom: 1.2rem;"}
        [:div {:style "display:flex; justify-content:space-between; margin-bottom:0.3rem;"}
         [:span {:style "font-size:0.85rem; font-weight:600; color:#276749;"} "🍎 Consumo"]
         [:span {:style "font-size:0.85rem; font-weight:700;"} (str consumo " kcal")]]
        [:div.barra-container [:div.barra-consumo {:style (str "width:" pct-consumo "%")}]]]
       [:div {:style "margin-bottom: 1.2rem;"}
        [:div {:style "display:flex; justify-content:space-between; margin-bottom:0.3rem;"}
         [:span {:style "font-size:0.85rem; font-weight:600; color:#9b2335;"} "🏃 Gasto"]
         [:span {:style "font-size:0.85rem; font-weight:700;"} (str gasto " kcal")]]
        [:div.barra-container [:div.barra-gasto {:style (str "width:" pct-gasto "%")}]]]
       [:div
        [:div {:style "display:flex; justify-content:space-between; margin-bottom:0.3rem;"}
         [:span {:style "font-size:0.85rem; font-weight:600; color:#3182ce;"} "🎯 % da TMB consumida"]
         [:span {:style "font-size:0.85rem; font-weight:700;"} (str pct-tmb "%")]]
        [:div.barra-container [:div.barra-tmb {:style (str "width:" pct-tmb "%")}]]]]

      (when (seq dicas)
        [:div.card
         [:h2 "💡 Dicas personalizadas para você"]
         (map (fn [d] [:div.dica-item [:span d]]) dicas)])

      [:div.card
       [:h2 "🕐 Atividade recente"]
       (if (empty? recentes)
         [:p {:style "color:#718096; text-align:center; padding:1rem;"}
          "Nenhuma atividade ainda. Comece registrando um alimento ou exercício!"]
         (map (fn [t]
                [:div.historico-item
                 [:div.historico-icon
                  {:class (if (= (:tipo t) "alimento") "icon-alimento" "icon-exercicio")}
                  (if (= (:tipo t) "alimento") "🍎" "🏃")]
                 [:div.historico-info
                  [:div.historico-nome (:nome t)]
                  [:div.historico-data (:data t)]]
                 [:div.historico-cal
                  {:class (if (= (:tipo t) "alimento") "verde" "vermelho")}
                  (str (when (and (:calorias t) (> (:calorias t) 0)) "+")
                       (:calorias t) " kcal")]])
              recentes))]

      [:div.acoes-rapidas
       [:a.acao-card {:href "/alimento"} [:div.acao-icon "🍎"] [:div.acao-label "Registrar Alimento"]]
       [:a.acao-card {:href "/exercicio"} [:div.acao-icon "🏃"] [:div.acao-label "Registrar Exercício"]]
       [:a.acao-card {:href "/extrato"} [:div.acao-icon "📋"] [:div.acao-label "Ver Extrato"]]
       [:a.acao-card {:href "/saldo"} [:div.acao-icon "⚖️"] [:div.acao-label "Ver Saldo"]]])))

(defn- pagina-usuario [msg tipo-msg]
  (let [usuario (api-get "/api/usuario")]
    (layout "Perfil"
      [:h1 "👤 Meu Perfil"]
      (when msg [:div {:class (str "alerta-" (or tipo-msg "sucesso"))} msg])
      (when usuario
        [:div.card
         [:h2 "Dados atuais"]
         [:div.stats-grid
          [:div.stat-card [:div.stat-icon "👤"] [:div.stat-value.verde (:nome usuario)] [:div.stat-label "Nome"]]
          [:div.stat-card [:div.stat-icon "⚖️"] [:div.stat-value.azul (str (:peso usuario) " kg")] [:div.stat-label "Peso"]]
          [:div.stat-card [:div.stat-icon "📏"] [:div.stat-value.roxo (str (:altura usuario) " cm")] [:div.stat-label "Altura"]]
          [:div.stat-card [:div.stat-icon "🎂"] [:div.stat-value.laranja (str (:idade usuario) " anos")] [:div.stat-label "Idade"]]
          [:div.stat-card [:div.stat-icon "👥"] [:div.stat-value {:style "font-size:1.1rem;"} (:sexo usuario)] [:div.stat-label "Sexo"]]]])
      [:div.card
       [:h2 (if usuario "Atualizar dados" "Cadastrar dados")]
       [:div.alerta-aviso "⚠️ Preencha todos os campos corretamente. Esses dados são usados para calcular sua TMB e IMC."]
       [:br]
       [:form {:method "POST" :action "/usuario"}
        [:div.form-grid
         [:div.form-group [:label "Nome completo"] [:input {:type "text" :name "nome" :placeholder "Ex: João Silva" :value (or (:nome usuario) "") :required true}]]
         [:div.form-group [:label "Peso (kg)"] [:input {:type "number" :name "peso" :placeholder "Ex: 70.5" :step "0.1" :min "1" :value (or (:peso usuario) "") :required true}]]
         [:div.form-group [:label "Altura (cm)"] [:input {:type "number" :name "altura" :placeholder "Ex: 175" :min "1" :value (or (:altura usuario) "") :required true}]]
         [:div.form-group [:label "Idade (anos)"] [:input {:type "number" :name "idade" :placeholder "Ex: 22" :min "1" :max "120" :value (or (:idade usuario) "") :required true}]]
         [:div.form-group [:label "Sexo"]
          [:select {:name "sexo" :required true}
           [:option {:value "" :disabled true :selected (nil? usuario)} "Selecione..."]
           [:option {:value "masculino" :selected (= (:sexo usuario) "masculino")} "Masculino"]
           [:option {:value "feminino" :selected (= (:sexo usuario) "feminino")} "Feminino"]]]]
        [:button.btn {:type "submit"} "💾 Salvar perfil"]]])))

(defn- pagina-alimento [msg tipo-msg]
  (layout "Registrar Alimento"
    [:h1 "🍎 Registrar Alimento"]
    (when msg [:div {:class (str "alerta-" (or tipo-msg "sucesso"))} msg])
    (datalist-alimentos)
    [:div.card
     [:div.alerta-info "💡 Use nomes em inglês para buscar as calorias automaticamente. Digite e veja as sugestões!"]
     [:br]
     [:form {:method "POST" :action "/alimento"}
      [:div.form-grid
       [:div.form-group
        [:label "Alimento (em inglês)"]
        [:input {:type "text" :name "nome" :placeholder "Ex: chicken breast" :list "lista-alimentos" :required true :autocomplete "off"}]]
       [:div.form-group
        [:label "Quantidade (gramas)"]
        [:input {:type "number" :name "quantidade" :placeholder "Ex: 150" :min "1" :required true}]]
       [:div.form-group
        [:label "Data"]
        [:input {:type "date" :name "data" :required true}]]]
      [:button.btn {:type "submit"} "➕ Registrar alimento"]]]))

(defn- pagina-exercicio [msg tipo-msg]
  (layout "Registrar Exercício"
    [:h1 "🏃 Registrar Exercício"]
    (when msg [:div {:class (str "alerta-" (or tipo-msg "sucesso"))} msg])
    (datalist-exercicios)
    [:div.card
     [:div.alerta-info "💡 Use nomes em inglês. Seu peso do perfil é usado para calcular o gasto calórico!"]
     [:br]
     [:form {:method "POST" :action "/exercicio"}
      [:div.form-grid
       [:div.form-group
        [:label "Exercício (em inglês)"]
        [:input {:type "text" :name "nome" :placeholder "Ex: running" :list "lista-exercicios" :required true :autocomplete "off"}]]
       [:div.form-group
        [:label "Duração (minutos)"]
        [:input {:type "number" :name "duracao" :placeholder "Ex: 30" :min "1" :required true}]]
       [:div.form-group
        [:label "Data"]
        [:input {:type "date" :name "data" :required true}]]]
      [:button.btn {:type "submit"} "➕ Registrar exercício"]]]))

(defn- pagina-extrato [inicio fim tipo]
  (let [params (remove nil?
                       [(when (and inicio (not (empty? inicio))) (str "inicio=" inicio))
                        (when (and fim (not (empty? fim))) (str "fim=" fim))
                        (when (and tipo (not (empty? tipo))) (str "tipo=" tipo))])
        query (when (seq params) (str "?" (clojure.string/join "&" params)))
        resultado (api-get (str "/api/extrato" query))
        transacoes (or (:transacoes resultado) [])]
    (layout "Extrato"
      [:h1 "📋 Extrato de Transações"]
      [:div.card
       [:h2 "Filtros"]
       [:form {:method "GET" :action "/extrato"}
        [:div.form-grid
         [:div.form-group [:label "Data inicial"] [:input {:type "date" :name "inicio" :value (or inicio "")}]]
         [:div.form-group [:label "Data final"] [:input {:type "date" :name "fim" :value (or fim "")}]]
         [:div.form-group [:label "Tipo"]
          [:select {:name "tipo"}
           [:option {:value "" :selected (empty? tipo)} "Todos"]
           [:option {:value "alimento" :selected (= tipo "alimento")} "🍎 Alimentos"]
           [:option {:value "exercicio" :selected (= tipo "exercicio")} "🏃 Exercícios"]]]]
        [:button.btn {:type "submit"} "🔍 Filtrar"]]]
      [:div.card
       [:h2 (str "Resultados (" (count transacoes) " registros)")]
       (if (empty? transacoes)
         [:p {:style "color:#718096; text-align:center; padding:2rem;"} "Nenhuma transação encontrada."]
         [:table
          [:tr [:th "Nome"] [:th "Tipo"] [:th "Data"] [:th "Detalhe"] [:th "Calorias"]]
          (map (fn [t]
                 [:tr
                  [:td [:strong (:nome t)]]
                  [:td [:span {:class (str "tag tag-" (:tipo t))} (:tipo t)]]
                  [:td (:data t)]
                  [:td {:style "color:#718096; font-size:0.85rem;"}
                   (if (= (:tipo t) "alimento") (str (:quantidade t) "g") (str (:duracao t) "min"))]
                  [:td {:class (if (= (:tipo t) "alimento") "verde" "vermelho") :style "font-weight:700;"}
                   (str (when (and (:calorias t) (> (:calorias t) 0)) "+") (:calorias t) " kcal")]])
               transacoes)])])))

(defn- pagina-saldo [inicio fim]
  (let [params (remove nil?
                       [(when (and inicio (not (empty? inicio))) (str "inicio=" inicio))
                        (when (and fim (not (empty? fim))) (str "fim=" fim))])
        query (when (seq params) (str "?" (clojure.string/join "&" params)))
        resultado (api-get (str "/api/saldo" query))
        saldo (or (:saldo resultado) 0)]
    (layout "Saldo"
      [:h1 "⚖️ Saldo Calórico"]
      [:div.card
       [:h2 "Filtrar por período"]
       [:form {:method "GET" :action "/saldo"}
        [:div.form-grid
         [:div.form-group [:label "Data inicial"] [:input {:type "date" :name "inicio" :value (or inicio "")}]]
         [:div.form-group [:label "Data final"] [:input {:type "date" :name "fim" :value (or fim "")}]]]
        [:button.btn {:type "submit"} "📊 Calcular saldo"]]]
      [:div.card
       [:h2 "Como é calculado o saldo?"]
       [:p {:style "font-size:0.9rem; color:#4a5568; line-height:1.6;"}
        "O saldo calórico é a diferença entre as calorias "
        [:strong "consumidas"] " (alimentos) e as calorias "
        [:strong "gastas"] " (exercícios)."]
       [:br]
       [:p {:style "font-size:0.9rem; color:#4a5568; font-family:monospace; background:#f7fafc; padding:0.8rem; border-radius:8px;"}
        "Saldo = Σ calorias dos alimentos − Σ calorias dos exercícios"]
       [:br]
       [:p {:style "font-size:0.85rem; color:#718096;"}
        "✅ Saldo positivo → consumiu mais do que gastou."
        [:br]
        "🔥 Saldo negativo → gastou mais do que consumiu (ideal para perda de peso)."]]
      [:div.card
       [:h2 "Resultado"]
       [:div.saldo-grande {:class (if (>= saldo 0) "verde" "vermelho")}
        (str (when (> saldo 0) "+") saldo " kcal")]
       [:p {:style "text-align:center; color:#718096; margin-top:0.5rem;"}
        (cond
          (> saldo 0) "✅ Você consumiu mais do que gastou."
          (< saldo 0) "🔥 Você gastou mais do que consumiu!"
          :else "⚖️ Consumo e gasto equilibrados!")]])))

(defn- pagina-como-usar []
  (layout "Como Usar"
    [:h1 "❓ Como Usar o CalTracker"]

    [:div.card
     [:h2 "📱 O que é o CalTracker?"]
     [:p {:style "font-size:0.95rem; line-height:1.7; color:#4a5568;"}
      "O CalTracker é uma calculadora de calorias que monitora seu consumo alimentar e gasto com exercícios. "
      "Ele usa a " [:strong "API Ninjas"] " para buscar automaticamente as calorias de alimentos e exercícios, "
      "e calcula sua " [:strong "TMB"] " (Taxa Metabólica Basal) e " [:strong "IMC"] " (Índice de Massa Corporal) "
      "com base no seu perfil."]]

    [:div.como-usar-grid

     [:div.card
      [:h2 "👤 1. Cadastro de Perfil"]
      [:p {:style "font-size:0.85rem; color:#718096; margin-bottom:1rem;"}
       "Faça isso primeiro! Os dados do perfil são usados para calcular TMB, IMC e gasto calórico dos exercícios."]
      [:div.passo [:div.passo-num "1"] [:div.passo-texto "Clique em " [:strong "Perfil"] " no menu"]]
      [:div.passo [:div.passo-num "2"] [:div.passo-texto "Preencha nome, peso, altura, idade e sexo"]]
      [:div.passo [:div.passo-num "3"] [:div.passo-texto "Clique em " [:strong "Salvar perfil"]]]
      [:hr.divider]
      [:p {:style "font-size:0.82rem; color:#718096;"}
       "💡 O peso é usado para calcular o gasto calórico dos exercícios na API Ninjas."]]

     [:div.card
      [:h2 "🍎 2. Registrar Alimento"]
      [:p {:style "font-size:0.85rem; color:#718096; margin-bottom:1rem;"}
       "Registre tudo que você comeu. As calorias são buscadas automaticamente!"]
      [:div.passo [:div.passo-num "1"] [:div.passo-texto "Clique em " [:strong "Alimento"] " no menu"]]
      [:div.passo [:div.passo-num "2"] [:div.passo-texto "Digite o nome em inglês (veja sugestões abaixo)"]]
      [:div.passo [:div.passo-num "3"] [:div.passo-texto "Informe a quantidade em gramas"]]
      [:div.passo [:div.passo-num "4"] [:div.passo-texto "Selecione a data do consumo"]]
      [:div.passo [:div.passo-num "5"] [:div.passo-texto "Clique em " [:strong "Registrar alimento"]]]
      [:hr.divider]
      [:p {:style "font-size:0.82rem; color:#718096;"} "⚠️ Use sempre nomes em inglês para melhores resultados."]]

     [:div.card
      [:h2 "🏃 3. Registrar Exercício"]
      [:p {:style "font-size:0.85rem; color:#718096; margin-bottom:1rem;"}
       "Registre suas atividades físicas. O gasto calórico é calculado com base no seu peso!"]
      [:div.passo [:div.passo-num "1"] [:div.passo-texto "Clique em " [:strong "Exercício"] " no menu"]]
      [:div.passo [:div.passo-num "2"] [:div.passo-texto "Digite o exercício em inglês"]]
      [:div.passo [:div.passo-num "3"] [:div.passo-texto "Informe a duração em minutos"]]
      [:div.passo [:div.passo-num "4"] [:div.passo-texto "Selecione a data"]]
      [:div.passo [:div.passo-num "5"] [:div.passo-texto "Clique em " [:strong "Registrar exercício"]]]
      [:hr.divider]
      [:p {:style "font-size:0.82rem; color:#718096;"} "💡 O peso do seu perfil é usado automaticamente no cálculo."]]

     [:div.card
      [:h2 "📋 4. Extrato"]
      [:p {:style "font-size:0.85rem; color:#718096; margin-bottom:1rem;"}
       "Veja todas as suas transações com filtros por data e tipo."]
      [:div.passo [:div.passo-num "1"] [:div.passo-texto "Clique em " [:strong "Extrato"] " no menu"]]
      [:div.passo [:div.passo-num "2"] [:div.passo-texto "Opcionalmente defina data inicial e final"]]
      [:div.passo [:div.passo-num "3"] [:div.passo-texto "Filtre por tipo: todos, alimentos ou exercícios"]]
      [:div.passo [:div.passo-num "4"] [:div.passo-texto "Clique em " [:strong "Filtrar"]]]
      [:hr.divider]
      [:p {:style "font-size:0.82rem; color:#718096;"} "💡 Sem filtros, mostra todas as transações."]]

     [:div.card
      [:h2 "⚖️ 5. Saldo Calórico"]
      [:p {:style "font-size:0.85rem; color:#718096; margin-bottom:1rem;"}
       "Veja o balanço entre o que consumiu e o que gastou."]
      [:div.passo [:div.passo-num "1"] [:div.passo-texto "Clique em " [:strong "Saldo"] " no menu"]]
      [:div.passo [:div.passo-num "2"] [:div.passo-texto "Opcionalmente filtre por período"]]
      [:div.passo [:div.passo-num "3"] [:div.passo-texto "Clique em " [:strong "Calcular saldo"]]]
      [:hr.divider]
      [:p {:style "font-size:0.82rem; color:#718096;"}
       "🔥 Saldo negativo = gastou mais que consumiu (bom para emagrecer!)"]]

     [:div.card
      [:h2 "🎯 TMB e IMC"]
      [:p {:style "font-size:0.85rem; line-height:1.6; color:#4a5568;"}
       [:strong "TMB"] " (Taxa Metabólica Basal): quantidade de calorias que seu corpo precisa por dia em repouso."]
      [:br]
      [:p {:style "font-size:0.85rem; line-height:1.6; color:#4a5568;"}
       [:strong "IMC"] " (Índice de Massa Corporal): medida que relaciona peso e altura."]
      [:br]
      [:table
       [:tr [:th "IMC"] [:th "Classificação"]]
       [:tr [:td "< 18,5"] [:td "Abaixo do peso"]]
       [:tr [:td "18,5 – 24,9"] [:td "Peso normal ✅"]]
       [:tr [:td "25 – 29,9"] [:td "Sobrepeso ⚠️"]]
       [:tr [:td "≥ 30"] [:td "Obesidade 🔴"]]]]]

    [:div.card
     [:h2 "🍎 Alimentos aceitos (use em inglês)"]
     [:div.pill-list
      (map #(vector :span.pill.pill-verde %) alimentos-sugeridos)]]

    [:div.card
     [:h2 "🏃 Exercícios aceitos (use em inglês)"]
     [:div.pill-list
      (map #(vector :span.pill.pill-azul %) exercicios-sugeridos)]]))

(defroutes app-routes
  (GET  "/"          []               (pagina-home))
  (GET  "/usuario"   [msg tipo]       (pagina-usuario msg tipo))
  (POST "/usuario"   [nome peso altura idade sexo]
        (let [resp (api-post "/api/usuario"
                             {:nome nome
                              :peso (Double/parseDouble peso)
                              :altura (Double/parseDouble altura)
                              :idade (Double/parseDouble idade)
                              :sexo sexo})]
          (if (:erro resp)
            (pagina-usuario (str "❌ " (:erro resp)) "erro")
            (pagina-usuario "✅ Perfil salvo com sucesso!" "sucesso"))))
  (GET  "/alimento"  [msg tipo]       (pagina-alimento msg tipo))
  (POST "/alimento"  [nome quantidade data]
        (let [resp (api-post "/api/alimento"
                             {:nome nome
                              :quantidade (Double/parseDouble quantidade)
                              :data data})]
          (if (:erro resp)
            (pagina-alimento (str "❌ " (:erro resp)) "erro")
            (pagina-alimento "✅ Alimento registrado com sucesso!" "sucesso"))))
  (GET  "/exercicio" [msg tipo]       (pagina-exercicio msg tipo))
  (POST "/exercicio" [nome duracao data]
        (let [resp (api-post "/api/exercicio"
                             {:nome nome
                              :duracao (Double/parseDouble duracao)
                              :data data})]
          (if (:erro resp)
            (pagina-exercicio (str "❌ " (:erro resp)) "erro")
            (pagina-exercicio "✅ Exercício registrado com sucesso!" "sucesso"))))
  (GET  "/extrato"   [inicio fim tipo] (pagina-extrato inicio fim tipo))
  (GET  "/saldo"     [inicio fim]      (pagina-saldo inicio fim))
  (GET  "/como-usar" []                (pagina-como-usar))
  (route/not-found "<h1>Página não encontrada</h1>"))

(def app
  (-> (wrap-defaults app-routes (assoc-in site-defaults [:security :anti-forgery] false))
      (wrap-params)))

(defn -main [& args]
  (run-jetty app {:port 3001 :join? true}))