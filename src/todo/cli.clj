(ns todo.cli
  (:require
   [clojure.string :as str]
   [lanterna.screen :as s]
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

(defn draw-line [scr line y selected?]
  (if selected?
    (s/put-string scr 0 y line {:fg :green})
      ;; reset colours
    (s/put-string scr 0 y line {:fg :default})))

(defn draw-menu [scr lines selected]
  (doseq [[y line] (map-indexed vector lines)]
    (draw-line scr line y (= y selected))))

(defn update-selection [selected key lines-count]
  (cond
    (= key :up) (mod (dec selected) lines-count)
    (= key :down) (mod (inc selected) lines-count)
    :else selected))

(defn menu-loop [scr lines]
  (loop [selected 0]
    (draw-menu scr lines selected)
    (s/redraw scr)
    (let [key (s/get-key scr)]
      (if (= key :enter)
        selected
        (recur (update-selection selected key (count lines)))))))

(defn main-list [scr]
  (let [lines ["TODO LIST"
               "-----------"
               "1. Show all jobs"
               "2. Show outstanding jobs"
               "3. Create job"
               "4. Change job status"
               "5. Delete completed jobs"]
        choice (menu-loop scr lines)]

    (s/stop scr)
    (println "You selected item:" choice)))

(defn -main
  [& args]
  (let [scr (s/get-screen)]
    (s/start scr)
    (main-list scr)
    (flush)
    (-> (read-line)
        str/trim
        process-response)))
