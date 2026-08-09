#!/usr/bin/env python3
from dataclasses import dataclass
from html import escape
from pathlib import Path
import argparse
import json
import sys
import tempfile
import zipfile

IGNORED_FIELDS = {"id", "createdAt", "updatedAt", "capturedAt", "correlationId"}


@dataclass(frozen=True)
class Difference:
    severity: str
    trace_key: str
    path: str
    message: str


def normalize(value):
    if isinstance(value, dict):
        return {
            key: normalize(child)
            for key, child in value.items()
            if key not in IGNORED_FIELDS
        }

    if isinstance(value, list):
        return [normalize(child) for child in value]

    return value


def compare_structure(trace_key, path, golden, candidate, differences):
    if type(golden) is not type(candidate):
        differences.append(Difference(
            "critical",
            trace_key,
            path,
            f"type changed from {type(golden).__name__} to {type(candidate).__name__}",
        ))
        return

    if isinstance(golden, dict):
        golden_keys = set(golden.keys()) - IGNORED_FIELDS
        candidate_keys = set(candidate.keys()) - IGNORED_FIELDS

        for key in sorted(golden_keys - candidate_keys):
            differences.append(Difference("critical", trace_key, f"{path}.{key}", "field missing in candidate"))

        for key in sorted(candidate_keys - golden_keys):
            differences.append(Difference("warning", trace_key, f"{path}.{key}", "new field in candidate"))

        for key in sorted(golden_keys & candidate_keys):
            compare_structure(trace_key, f"{path}.{key}", golden[key], candidate[key], differences)

    elif isinstance(golden, list):
        if len(golden) != len(candidate):
            differences.append(Difference(
                "critical",
                trace_key,
                path,
                f"list size changed from {len(golden)} to {len(candidate)}",
            ))

        for index, (left, right) in enumerate(zip(golden, candidate)):
            compare_structure(trace_key, f"{path}[{index}]", left, right, differences)

    elif golden not in (None, "") and candidate in (None, ""):
        differences.append(Difference("critical", trace_key, path, "candidate became empty"))


def materialize_input(input_path, temporary_directory):
    path = Path(input_path)
    if path.is_dir():
        return path

    if path.is_file() and path.suffix == ".zip":
        destination = temporary_directory / path.stem
        destination.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(path) as archive:
            archive.extractall(destination)
        return destination

    raise ValueError(f"Trace input must be a directory or .zip file: {input_path}")


def load_traces(trace_input):
    traces = {}
    for trace_file in Path(trace_input).glob("*.json"):
        trace = json.loads(trace_file.read_text())
        normalized_trace = normalize(trace)
        key_payload = {
            "className": normalized_trace["className"],
            "methodName": normalized_trace["methodName"],
            "parameters": normalized_trace["parameters"],
        }
        key = json.dumps(key_payload, sort_keys=True, default=str)
        traces.setdefault(key, []).append(normalized_trace)

    return {key: sorted(value, key=lambda trace: json.dumps(trace, sort_keys=True, default=str)) for key, value in traces.items()}


def compare_trace_group(key, golden_group, candidate_group, differences):
    if len(golden_group) != len(candidate_group):
        differences.append(Difference(
            "critical",
            key,
            "calls",
            f"call count changed from {len(golden_group)} to {len(candidate_group)}",
        ))

    for index, (golden_trace, candidate_trace) in enumerate(zip(golden_group, candidate_group)):
        compare_structure(key, f"trace[{index}]", golden_trace, candidate_trace, differences)


def compare_loaded_traces(golden_traces, candidate_traces):
    differences = []

    for key in sorted(golden_traces.keys() - candidate_traces.keys()):
        differences.append(Difference("critical", key, "trace", "missing candidate trace"))

    for key in sorted(candidate_traces.keys() - golden_traces.keys()):
        differences.append(Difference("warning", key, "trace", "new candidate trace"))

    for key in sorted(golden_traces.keys() & candidate_traces.keys()):
        compare_trace_group(key, golden_traces[key], candidate_traces[key], differences)

    return differences


def write_markdown_report(report_file, differences):
    content = ["# Golden Master Comparison Report", ""]
    if differences:
        content.append("## Differences")
        content.extend(
            f"- **{difference.severity.upper()}** `{difference.path}`: {difference.message} ({difference.trace_key})"
            for difference in differences
        )
    else:
        content.append("No critical differences detected.")

    Path(report_file).write_text("\n".join(content))


def write_html_report(report_file, golden_input, candidate_input, differences):
    critical_count = sum(1 for difference in differences if difference.severity == "critical")
    warning_count = sum(1 for difference in differences if difference.severity == "warning")
    status = "FAILED" if critical_count else "PASSED"
    status_class = "failed" if critical_count else "passed"

    rows = "".join(
        f"""
        <tr>
            <td><span class="badge {escape(difference.severity)}">{escape(difference.severity.upper())}</span></td>
            <td><code>{escape(difference.path)}</code></td>
            <td>{escape(difference.message)}</td>
            <td><code>{escape(difference.trace_key)}</code></td>
        </tr>
        """
        for difference in differences
    )

    if not rows:
        rows = """
        <tr>
            <td colspan="4" class="empty">No critical differences detected.</td>
        </tr>
        """

    html = f"""<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <title>Golden Master Comparison Report</title>
    <style>
        :root {{ color-scheme: light dark; font-family: Inter, ui-sans-serif, system-ui, sans-serif; }}
        body {{ margin: 0; background: #f8fafc; color: #0f172a; }}
        main {{ max-width: 1120px; margin: 0 auto; padding: 32px 20px; }}
        .hero {{ background: #ffffff; border: 1px solid #e2e8f0; border-radius: 18px; padding: 24px; box-shadow: 0 12px 30px rgb(15 23 42 / 8%); }}
        h1 {{ margin: 0 0 8px; font-size: clamp(28px, 4vw, 42px); }}
        .status {{ display: inline-flex; margin-top: 16px; padding: 8px 12px; border-radius: 999px; font-weight: 800; letter-spacing: .04em; }}
        .status.passed {{ background: #dcfce7; color: #166534; }}
        .status.failed {{ background: #fee2e2; color: #991b1b; }}
        .grid {{ display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 16px; margin: 20px 0; }}
        .card {{ background: #ffffff; border: 1px solid #e2e8f0; border-radius: 14px; padding: 16px; }}
        .label {{ color: #64748b; font-size: 13px; text-transform: uppercase; letter-spacing: .08em; }}
        .value {{ margin-top: 8px; font-size: 24px; font-weight: 800; }}
        table {{ width: 100%; border-collapse: collapse; background: #ffffff; border-radius: 14px; overflow: hidden; border: 1px solid #e2e8f0; }}
        th, td {{ padding: 12px; text-align: left; vertical-align: top; border-bottom: 1px solid #e2e8f0; }}
        th {{ background: #f1f5f9; font-size: 13px; text-transform: uppercase; letter-spacing: .06em; color: #475569; }}
        code {{ white-space: pre-wrap; word-break: break-word; }}
        .badge {{ display: inline-block; padding: 4px 8px; border-radius: 999px; font-size: 12px; font-weight: 800; }}
        .badge.critical {{ background: #fee2e2; color: #991b1b; }}
        .badge.warning {{ background: #fef3c7; color: #92400e; }}
        .empty {{ text-align: center; color: #166534; font-weight: 700; }}
        @media (prefers-color-scheme: dark) {{
            body {{ background: #020617; color: #e2e8f0; }}
            .hero, .card, table {{ background: #0f172a; border-color: #1e293b; }}
            th {{ background: #111827; color: #cbd5e1; }}
            th, td {{ border-color: #1e293b; }}
            .label {{ color: #94a3b8; }}
        }}
        @media (max-width: 768px) {{ .grid {{ grid-template-columns: 1fr; }} }}
    </style>
</head>
<body>
    <main>
        <section class="hero">
            <h1>Golden Master Comparison Report</h1>
            <p>Compares captured golden traces against candidate traces to detect migration regressions.</p>
            <div class="status {status_class}">{status}</div>
        </section>

        <section class="grid" aria-label="summary">
            <div class="card"><div class="label">Critical Differences</div><div class="value">{critical_count}</div></div>
            <div class="card"><div class="label">Warnings</div><div class="value">{warning_count}</div></div>
            <div class="card"><div class="label">Ignored Fields</div><div class="value">{len(IGNORED_FIELDS)}</div></div>
        </section>

        <section class="card">
            <p><strong>Golden input:</strong> <code>{escape(str(golden_input))}</code></p>
            <p><strong>Candidate input:</strong> <code>{escape(str(candidate_input))}</code></p>
            <p><strong>Ignored fields:</strong> <code>{escape(', '.join(sorted(IGNORED_FIELDS)))}</code></p>
        </section>

        <h2>Differences</h2>
        <table>
            <thead>
                <tr><th>Severity</th><th>Path</th><th>Message</th><th>Trace</th></tr>
            </thead>
            <tbody>{rows}</tbody>
        </table>
    </main>
</body>
</html>
"""
    Path(report_file).write_text(html)


def compare(golden_input, candidate_input, report_file):
    with tempfile.TemporaryDirectory() as temp_directory:
        temporary_directory = Path(temp_directory)
        golden_path = materialize_input(golden_input, temporary_directory)
        candidate_path = materialize_input(candidate_input, temporary_directory)
        golden_traces = load_traces(golden_path)
        candidate_traces = load_traces(candidate_path)
        differences = compare_loaded_traces(golden_traces, candidate_traces)

    report_path = Path(report_file)
    if report_path.suffix == ".md":
        write_markdown_report(report_path, differences)
    else:
        write_html_report(report_path, golden_input, candidate_input, differences)

    return 1 if any(difference.severity == "critical" for difference in differences) else 0


def parse_args(argv):
    parser = argparse.ArgumentParser(description="Compare golden master traces and generate an HTML or Markdown report.")
    parser.add_argument("golden", help="Golden trace directory or ZIP file")
    parser.add_argument("candidate", help="Candidate trace directory or ZIP file")
    parser.add_argument("report", help="Report file. Use .html for HTML or .md for Markdown")
    return parser.parse_args(argv)


if __name__ == "__main__":
    args = parse_args(sys.argv[1:])
    raise SystemExit(compare(args.golden, args.candidate, args.report))
