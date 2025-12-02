(ns todo.api
  (:require
   [todo.data :as db]))

(defn get-jobs []
  @db/jobs)

(defonce column-names ["ID" "Status" "Title"])

(defn convert-jobs-to-rows [jobs]
  (map (fn [job] [(job :job/id) (job :job/status)
                  (job :job/title)]) jobs))

(defn get-largest [a b]
  (if (> a b)
    a
    b))

(defn calculate-column-legths [rows]
  (reduce (fn [acc row]
            (map rows (get-largest acc row))) []))

(defn todo? [job]
  (= (:job/status job) :todo))

(defn done? [job]
  (= (:job/status job) :done))

(defn get-outstanding-jobs [jobs]
  (filter todo? jobs))

(defn get-completed-jobs [jobs]
  (filter done? jobs))

(defn print-friendly-name! [jobs]
  (->> jobs
       (map :job/title)
       (run! println)))

(defn list-jobs []
  (->> (get-jobs)
       (print-friendly-name!)))

(defn list-outstanding-jobs []
  (->>
   (get-jobs)
   (get-outstanding-jobs)
   (print-friendly-name!)))

(defn create-job []
  (println "Job Title")
  (flush)
  (let [title (read-line)]
    {:job/id (random-uuid)
     :job/title title
     :job/status :todo
     :job/created (java.time.Instant/now)}))

(defn delete-completed-jobs! []
  (swap! db/jobs #(remove done? %)))

(defn update-job-list! [new-job]
  (swap! db/jobs conj new-job))

(defn add-job-to-list! []
  (->> (create-job)
       update-job-list!)
  (get-jobs))

(defn change-job-status! []
  (println "TODO"))

(comment
  (print-friendly-name! (get-outstanding-jobs @db/jobs))
  (convert-jobs-to-rows (get-jobs))
  (get-largest 1 3)
  (get-largest 3 1)
  (calculate-column-legths (convert-jobs-to-rows @db/jobs)))
