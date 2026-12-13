from flask import Flask, render_template, request
import math

app = Flask(__name__)

def number(form, key, label):
    try:
        value = float(form.get(key, ""))
        if not math.isfinite(value) or value <= 0:
            raise ValueError
        return value
    except (TypeError, ValueError):
        raise ValueError(f"{label} must be a positive number.")

@app.route("/", methods=["GET"])
def home():
    return render_template("index.html")

@app.route("/airflow", methods=["GET", "POST"])
def airflow():
    result = None
    error = None
    if request.method == "POST":
        try:
            load_kw = number(request.form, "load_kw", "Cooling load")
            delta_t = number(request.form, "delta_t", "Supply/room temperature difference")
            # Sensible heat: Q(W) = 1.2 * airflow(L/s) * deltaT(K)
            airflow_ls = load_kw * 1000 / (1.2 * delta_t)
            airflow_cfm = airflow_ls * 2.11888
            result = {"ls": round(airflow_ls, 1), "cfm": round(airflow_cfm, 1),
                      "m3h": round(airflow_ls * 3.6, 1)}
        except ValueError as exc:
            error = str(exc)
    return render_template("airflow.html", result=result, error=error)

@app.route("/duct", methods=["GET", "POST"])
def duct():
    result = None
    error = None
    if request.method == "POST":
        try:
            airflow_cfm = number(request.form, "airflow_cfm", "Airflow")
            velocity_fpm = number(request.form, "velocity_fpm", "Design velocity")
            area_ft2 = airflow_cfm / velocity_fpm
            area_m2 = area_ft2 * 0.092903
            # Equivalent square duct side, mm
            side_mm = math.sqrt(area_m2) * 1000
            result = {"area": round(area_m2, 4), "side": round(side_mm),
                      "velocity": round(velocity_fpm * 0.00508, 2)}
        except ValueError as exc:
            error = str(exc)
    return render_template("duct.html", result=result, error=error)

@app.route("/boq", methods=["GET", "POST"])
def boq():
    result = None
    error = None
    if request.method == "POST":
        try:
            length = number(request.form, "length", "Duct length")
            width = number(request.form, "width", "Duct width")
            height = number(request.form, "height", "Duct height")
            qty = number(request.form, "qty", "Quantity")
            # Straight rectangular duct surface area, excluding seams/waste
            area_each = 2 * (width + height) * length / 1_000_000
            total = area_each * qty
            result = {"each": round(area_each, 3), "total": round(total, 3),
                      "with_waste": round(total * 1.10, 3)}
        except ValueError as exc:
            error = str(exc)
    return render_template("boq.html", result=result, error=error)

if __name__ == "__main__":
    app.run(host="0.0.0.0", port= int(__import__("os").environ.get("PORT", 5000)), debug=False)
