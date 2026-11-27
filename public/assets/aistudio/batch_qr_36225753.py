import csv
import os

import qrcode
from qrcode.constants import ERROR_CORRECT_H


def batch_generate_qr(csv_path: str, output_dir: str = "qr_output"):
    """
    Batch-generates high-resolution QR codes from a CSV file with custom colors.
    Expected CSV columns: filename, url, fg_color, bg_color
    """
    if not os.path.exists(output_dir):
        os.makedirs(output_dir)
        print(f"📁 Created output directory: {output_dir}")

    if not os.path.exists(csv_path):
        print(f"❌ Error: CSV file '{csv_path}' not found.")
        return

    success_count = 0
    fail_count = 0

    with open(csv_path, mode='r', encoding='utf-8') as file:
        reader = csv.DictReader(file)

        if not reader.fieldnames or 'filename' not in reader.fieldnames or 'url' not in reader.fieldnames:
            print("❌ Error: CSV must contain at least 'filename' and 'url' column headers.")
            return

        for row in reader:
            filename = row['filename'].strip()
            url = row['url'].strip()

            # Extract custom colors with sensible defaults
            fg_color = row.get('fg_color', '').strip() or 'black'
            bg_color = row.get('bg_color', '').strip() or 'white'

            if not filename or not url:
                continue

            if not filename.lower().endswith(('.png', '.jpg', '.jpeg')):
                filename += '.png'

            output_path = os.path.join(output_dir, filename)

            try:
                qr = qrcode.QRCode(
                    version=None,
                    error_correction=ERROR_CORRECT_H,
                    box_size=12,
                    border=4,
                )
                qr.add_data(url)
                qr.make(fit=True)

                # Generate image with custom foreground and background colors
                img = qr.make_image(fill_color=fg_color, back_color=bg_color)
                # JPEG can't save the 1-bit QR image; convert first.
                if filename.lower().endswith(('.jpg', '.jpeg')):
                    img = img.convert('RGB')
                img.save(output_path)

                print(f"✅ Generated: {output_path} | FG: {fg_color} | BG: {bg_color} -> {url}")
                success_count += 1
            except Exception as e:
                print(f"❌ Failed to generate QR for '{filename}': {e}")
                fail_count += 1

    print(f"\n✨ Batch complete! Successfully generated: {success_count} | Failed: {fail_count}")


if __name__ == "__main__":
    # Automatically generate a sample colored CSV for testing if none exists
    sample_csv = "colored_urls.csv"
    if not os.path.exists(sample_csv):
        with open(sample_csv, mode='w', encoding='utf-8', newline='') as f:
            writer = csv.writer(f)
            writer.writerow(["filename", "url", "fg_color", "bg_color"])
            writer.writerow(["sovereign_hub", "https://sovereign.local", "#0f172a", "#ffffff"])
            writer.writerow(["github_profile", "https://github.com", "#2563eb", "#f8fafc"])
            writer.writerow(["alert_node", "https://emergency.local", "#dc2626", "#fef2f2"])
        print(f"📝 Created sample CSV file with custom colors: {sample_csv}")

    batch_generate_qr(sample_csv)
