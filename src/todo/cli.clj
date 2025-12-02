(ns todo.cli
  (:require
   [clojure.string :as str]
   [lanterna.terminal :as t]
   [todo.api :as api]))

(defonce column-names ["ID" "Status" "Title"])

(defn process-response [resp]
  (cond
    (= resp "1") (api/list-jobs)
    (= resp "2") (println (api/list-outstanding-jobs))
    (= resp "3") (api/add-job-to-list!)
    (= resp "4") (api/change-job-status!)
    (= resp "5") (api/delete-completed-jobs!)
    :else (println "Unrecognised")))

(defn draw-line [term line y selected?]
  (t/move-cursor term 0 y)
  (if selected?
    (do
      (t/set-fg-color term :green)
      (t/put-string term line)
      ;; reset colours
      (t/set-fg-color term :default))
    (do
      (t/set-fg-color term :default)
      (t/put-string term line))))

(defn draw-menu [term lines selected]
  (doseq [[y line] (map-indexed vector lines)]
    (draw-line term line y (= y selected))))

(defn update-selection [selected key lines-count]
  (cond
    (= key :up) (mod (dec selected) lines-count)
    (= key :down) (mod (inc selected) lines-count)
    :else selected))

(defn menu-loop [term lines]
  (loop [selected 0]
    (draw-menu term lines selected)
    (let [key (t/get-key term)]
      (if key :enter)
      selected
      (recur (update-selection selected key (count lines))))))

(defn main-list [term]
  (let [lines ["TODO LIST"
               "-----------"
               "1. Show all jobs"
               "2. Show outstanding jobs"
               "3. Create job"
               "4. Change job status"
               "5. Delete completed jobs"]
        choice (menu-loop term lines)]
    (t/stop term)
    (println "You selected item:" choice)))

(defn -main
  [& args]
  (let [term (t/get-terminal)]
    (t/start term)
    (t/set-cursor-visible term false)
    (main-list term)
    (flush)
    (-> (read-line)
        str/trim
        process-response)))
