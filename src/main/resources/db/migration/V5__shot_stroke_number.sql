-- The player's stroke number on the hole (e.g. 3 for the third stroke), so analysis can
-- tell when on a hole bad shots happen. shot_number stays the order the shots were logged in.
-- Optional: shots logged before this column existed have no stroke number.
ALTER TABLE shots ADD COLUMN stroke_number INTEGER;
