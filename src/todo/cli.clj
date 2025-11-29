(ns todo.cli
  (:require
   [clojure.string :as str]
   [todo.data :as db]))

(comment

  (defn update-job [] (println "TODO"))

  (defn complete-job [] (println "TODO"))

  (defn jobs-by-status [status] (println "TODO"))

  (defn stats [] (println "TODO")))

(defn list-jobs []
  (let [jobs @db/jobs]
    (println (or (seq jobs)
                 "No jobs in list"))))

(defn create-job []
  (println "Job Title")
  (flush)
  (let [title (read-line)]
    {:job/id (random-uuid)
     :job/title title
     :job/status :todo
     :job/created (java.time.Instant/now)}))

(defn update-job-list [new-job]
  (swap! db/jobs conj new-job))

(defn add-job-to-list []
  (-> (create-job)
      update-job-list)
  (list-jobs))

(defn process-response [resp]
  (cond
    (= resp "1") (list-jobs)
    (= resp "2") (add-job-to-list)
    :else (println "Unrecognised")))

(defn main-list []
  (println "Todo list")
  (println "----------")
  (println "1. Show list")
  (println "2. Create job"))

(defn -main
  "I don't do a whole lot ... yet."
  [& args]
  (main-list)
  (flush)
  (-> (read-line)
      str/trim
      process-response))

(comment
  (process-response "1")
  (process-response "2")
  (process-response "1"))
