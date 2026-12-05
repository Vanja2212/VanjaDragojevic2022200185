// Primer podataka u istom obliku kakav aplikacija ocekuje (CategoryModel / SongModel).
const cover = (n) => `https://picsum.photos/seed/vanja${n}/400/400`;
const audio = (n) => `https://www.soundhelix.com/examples/mp3/SoundHelix-Song-${n}.mp3`;

export const songs = {
  song1: { id: 'song1', title: 'Song One', subtitle: 'SoundHelix', url: audio(1), coverUrl: cover(1), count: 3 },
  song2: { id: 'song2', title: 'Song Two', subtitle: 'SoundHelix', url: audio(2), coverUrl: cover(2), count: 8 },
  song3: { id: 'song3', title: 'Song Three', subtitle: 'SoundHelix', url: audio(3), coverUrl: cover(3), count: 1 },
  song4: { id: 'song4', title: 'Song Four', subtitle: 'SoundHelix', url: audio(4), coverUrl: cover(4) },
};

export const category = {
  rock: { name: 'Rock', coverUrl: cover(10), songs: ['song1', 'song2'] },
  pop: { name: 'Pop', coverUrl: cover(11), songs: ['song3', 'song4'] },
};

export const sections = {
  section_1: { name: 'Trending', coverUrl: cover(20), songs: ['song1', 'song2'] },
  section_2: { name: 'New releases', coverUrl: cover(21), songs: ['song3', 'song4'] },
  section_3: { name: 'Chill', coverUrl: cover(22), songs: ['song2', 'song3'] },
  mostly_played: { name: 'Mostly played', coverUrl: cover(23), songs: [] },
};
