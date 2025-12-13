(ns todo.cli
  (:require
   [clojure.string :as str]
   [lanterna.screen :as s]
   [todo.api :as api]
   [todo.input :as input]))

(defonce column-names ["ID" "Status" "Title"])

(defn draw-line [scr line y selected?]
  (if selected?
    (s/put-string scr 0 y line {:fg :green})
      ;; reset colours
    (s/put-string scr 0 y line {:fg :default})))

(defn draw-menu [scr lines selected]
  (s/clear scr)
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
    (s/move-cursor scr 0 selected)
    (s/redraw scr)
    (let [key (s/get-key-blocking scr)]
      (cond (= key :enter) selected
            (= key :escape) :quit
            :else
            (recur (update-selection selected key (count lines)))))))

(defn main-list [scr]
  (let [lines ["Show all jobs"
               "Show outstanding jobs"
               "Create job"
               "Change job status"
               "Delete completed jobs"]
        choice (menu-loop scr lines)]
    choice))

(defn jobs->lines [jobs]
  (mapv (fn [job] (str (:job/title job) " [" (:job/status job) "]"))
        jobs))

(defn output-response [scr jobs]
  "output lines from callback function"
  (let [lines (jobs->lines (jobs))]
    (menu-loop scr lines)))

(defn create-job [scr]
  (let [title (input/read-str scr "Title:")
        job (api/create-job title)]
    (api/update-job-list! job))
  (output-response scr api/list-jobs))

(defn process-response [scr resp]
  (cond
    (= resp 0) (output-response scr api/list-jobs)
    (= resp 1) (output-response  scr api/list-outstanding-jobs)
    (= resp 2) (create-job scr)
    (= resp 3) (api/change-job-status!)
    (= resp 4) (api/delete-completed-jobs!)
    :else (println "Unrecognised")))

(defn -main
  [& args]
  (let [scr (s/get-screen)]
    (s/start scr)
    (loop []
      (let [resp (main-list scr)]
        (if (= resp :quit) (s/stop scr)
            (do
              (process-response scr resp)
              (recur)))))))

(comment
  (let [scr (s/get-screen)]
    (s/start scr)
    (output-response scr api/list-jobs)
    (s/stop scr)))
